package com.sakura.oj.sandbox.server.java;

import ch.qos.logback.classic.Level;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.StrUtil;
import cn.hutool.dfa.WordTree;
import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.CreateContainerCmd;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.command.ExecCreateCmdResponse;
import com.github.dockerjava.api.model.*;
import com.github.dockerjava.core.DockerClientBuilder;
import com.github.dockerjava.httpclient5.ApacheDockerHttpClient;
import com.sakura.oj.sandbox.CodeSandbox;
import com.sakura.oj.sandbox.constants.CommonConstant;
import com.sakura.oj.sandbox.constants.JudgeConstant;
import com.sakura.oj.sandbox.enums.CodeSandBoxStatusEnums;
import com.sakura.oj.sandbox.model.ExecuteCodeRequest;
import com.sakura.oj.sandbox.model.ExecuteCodeResponse;
import com.sakura.oj.sandbox.model.ExecuteMessage;
import com.sakura.oj.sandbox.model.JudgeInfo;
import com.sakura.oj.sandbox.utils.ProcessUtil;
import com.sakura.oj.sandbox.utils.DockerExecuteCallback;
import com.sakura.oj.sandbox.utils.DockerMemoryUtils;
import lombok.extern.slf4j.Slf4j;
import ch.qos.logback.classic.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StopWatch;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Java代码沙箱实现类 - 使用Docker容器实现隔离执行
 */
@Slf4j
public class JavaDockerCodeSandbox implements CodeSandbox {

    // 日志配置
    private static final Logger dockerLogger = (Logger) LoggerFactory.getLogger("com.github.dockerjava");
    private static final Logger clientLogger = (Logger) LoggerFactory.getLogger("org.apache.hc.client5.http");

    // 命令配置
    private static final String[] RUN_CMD = new String[]{"java", "-cp", "/home/user/code", "Main"};
    private static final String COMPILE_CMD = "javac -encoding utf-8 %s";
    private static final String CODE_FILE_NAME = CommonConstant.GLOBAL_NAME + ".java";
    private static final String GLOBAL_CODE_PATH = CommonConstant.GLOBAL_CODE_DIR;

    // Docker配置
    private static final String DOCKER_IMAGE = "openjdk:17-slim";
    private static final int EXECUTE_TIMEOUT_SECONDS = 5;

    // 安全配置 - 敏感词过滤
    private static final List<String> BLACK_LIST = List.of("Files", "exec", "Runtime");
    private static final WordTree WORD_TREE;

    static {
        // 初始化字典树和日志级别
        WORD_TREE = new WordTree();
        WORD_TREE.addWords(BLACK_LIST);
        // 设置 docker java的日志等级
        dockerLogger.setLevel(Level.INFO);
        clientLogger.setLevel(Level.INFO);
    }

    @Override
    public ExecuteCodeResponse executeCode(ExecuteCodeRequest executeCodeRequest) {
        // 1. 安全检查 - 检查代码是否包含敏感词
        if (isCodeDangerous(executeCodeRequest.getCode())) {
            return getExecuteCodeResponse(
                    new RuntimeException("代码中包含敏感词"),
                    CodeSandBoxStatusEnums.DANGEROUS_CODE
            );
        }

        // 2. 准备用户代码文件
        String userCodeParentPath = prepareUserCodeDirectory();
        File userCodeFile = writeUserCodeToFile(executeCodeRequest.getCode(), userCodeParentPath);

        // 3. 编译代码
        try {
            compileUserCode(userCodeFile);
        } catch (IOException e) {
            return getExecuteCodeResponse(e, CodeSandBoxStatusEnums.COMPILE_FAILED);
        }

        // 4. 使用Docker执行代码
        return executeCodeInDocker(executeCodeRequest, userCodeParentPath);
    }

    /**
     * 检查代码是否包含危险内容
     */
    private boolean isCodeDangerous(String code) {
        return WORD_TREE.isMatch(code);
    }

    /**
     * 准备用户代码目录
     */
    private String prepareUserCodeDirectory() {
        return GLOBAL_CODE_PATH + File.separator  + UUID.randomUUID();
    }

    /**
     * 将用户代码写入文件
     */
    private File writeUserCodeToFile(String code, String userCodeParentPath) {
        String userCodePath = userCodeParentPath + File.separator + CODE_FILE_NAME;
        return FileUtil.writeString(code, userCodePath, StandardCharsets.UTF_8);
    }

    /**
     * 编译用户代码
     */
    private void compileUserCode(File userCodeFile) throws IOException {
        String compileCommand = String.format(COMPILE_CMD, userCodeFile.getAbsoluteFile());
        Process compileProcess = Runtime.getRuntime().exec(compileCommand);
        ExecuteMessage executeMessage = ProcessUtil.getExecuteMessage(compileProcess);

        if (JudgeConstant.NORMAL_EXIT_CODE != executeMessage.getExitCode()) {
            throw new IOException(executeMessage.getMessage());
        }
        log.info("编译成功");
    }

    /**
     * 在Docker中执行代码
     */
    private ExecuteCodeResponse executeCodeInDocker(ExecuteCodeRequest executeCodeRequest, String userCodeParentPath) {
        // 创建Docker客户端
        ApacheDockerHttpClient httpClient = createDockerHttpClient();

        List<String> outputList = new ArrayList<>();
        List<JudgeInfo> judgeInfoList = new ArrayList<>();

        try (DockerClient dockerClient = DockerClientBuilder.getInstance().withDockerHttpClient(httpClient).build()) {
            // 创建并启动容器
            String containerId = createAndStartContainer(dockerClient, userCodeParentPath);

            // 执行用户代码
            List<String> inputList = executeCodeRequest.getInputList();
            for (String args : inputList) {
                // 上传代码到容器
                ExecutionResult result = executeInContainer(dockerClient, containerId, args);

                // 收集结果
                outputList.add(result.output());
                judgeInfoList.add(result.judgeInfo());
            }

            // 清理容器
            cleanupContainer(dockerClient, containerId);

            // 返回结果
            return createSuccessResponse(outputList, judgeInfoList);
        } catch (Exception e) {
            log.error("执行Docker代码沙箱时出错", e);
            return getExecuteCodeResponse(e, CodeSandBoxStatusEnums.RUNTIME_ERROR);
        } finally {
            // 删除生成的文件
            FileUtil.del(userCodeParentPath);
        }
    }

    /**
     * 创建Docker HTTP客户端
     */
    private ApacheDockerHttpClient createDockerHttpClient() {
        String osName = System.getProperty("os.name").toLowerCase();
        if (osName.contains("windows")) {
            // Windows系统使用命名管道
            return new ApacheDockerHttpClient.Builder()
                    .dockerHost(URI.create("npipe:////./pipe/docker_engine"))
                    .build();
        } else {
            // Linux/Mac系统使用Unix socket
            return new ApacheDockerHttpClient.Builder()
                    .dockerHost(URI.create("unix:///var/run/docker.sock"))
                    .build();
        }
    }

    /**
     * 创建并启动Docker容器
     */
    private String createAndStartContainer(DockerClient dockerClient, String userCodeParentPath) {
        // 创建容器配置
        CreateContainerCmd containerCmd = dockerClient.createContainerCmd(DOCKER_IMAGE);
        HostConfig hostConfig = new HostConfig();
        // 设置资源限制
        hostConfig.withMemory(512 * 1024 * 1024L); // 设置内存限制为512MB
        hostConfig.withCpuCount(1L); // 限制CPU为1核
        hostConfig.withCapAdd(Capability.SYS_PTRACE); // 允许调试
        hostConfig.withBinds(new Bind(userCodeParentPath, new Volume("/home/user/code")));
        
        // 启用内存使用量统计
        hostConfig.withMemorySwappiness(0L); // 禁用内存交换
        hostConfig.withOomKillDisable(true); // 禁用OOM Killer
        hostConfig.withReadonlyRootfs(true); // 禁止向root目录写入文件 只读状态
        
        // 创建容器
        CreateContainerResponse createContainerResponse = containerCmd.withHostConfig(hostConfig)
                .withName(UUID.fastUUID().toString())
                .withEnv("TERM=xterm") // 添加终端类型环境变量
                .withNetworkDisabled(true) // 禁止使用网络
                .withAttachStdin(true)
                .withAttachStderr(true)
                .withAttachStdout(true)
                .withTty(true)
                .exec();
        
        String containerId = createContainerResponse.getId();
        log.info("Java代码容器环境创建成功,容器id: {}", containerId);

        // 启动容器
        dockerClient.startContainerCmd(containerId).exec();
        
        return containerId;
    }

    /**
     * 在容器中执行代码并获取结果
     */
    private ExecutionResult executeInContainer(DockerClient dockerClient, String containerId, String args) throws InterruptedException, IOException {
        // 准备输入
        String[] inputArgs = args.split(" ");
        String input = StrUtil.join("\r\n", (Object) inputArgs) + "\r\n";
        log.info("执行输入: {}", input);

        // 创建执行命令
        ExecCreateCmdResponse execCmd = dockerClient.execCreateCmd(containerId)
                .withCmd(RUN_CMD)
                .withAttachStdin(true)
                .withAttachStdout(true)
                .withAttachStderr(true)
                .exec();

        // 捕获输出
        StringBuilder output = new StringBuilder();
        StringBuilder error = new StringBuilder();

        // 执行并计时
        StopWatch stopWatch = new StopWatch();

        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes())) {
            stopWatch.start();
            dockerClient.execStartCmd(execCmd.getId())
                    .withStdIn(inputStream)
                    .exec(new DockerExecuteCallback(output, error))
                    .awaitCompletion(EXECUTE_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            stopWatch.stop();
        }
        long executionTime = stopWatch.getLastTaskTimeMillis();
        
        // 获取内存使用情况 - 使用单次获取更可靠
        long memoryUsageKb = DockerMemoryUtils.getMemoryUsageSingle(dockerClient, containerId);
        log.info("代码执行耗时: {}ms, 内存使用: {}KB", executionTime, memoryUsageKb);

        // 创建判题信息
        JudgeInfo judgeInfo = new JudgeInfo();
        judgeInfo.setTime(executionTime);
        judgeInfo.setMemory(memoryUsageKb); // 设置内存使用量（KB）

        // 如果有错误信息，记录错误
        if (!error.isEmpty()) {
            judgeInfo.setMessage(error.toString());
            log.warn("代码执行错误: {}", error);
        }
        
        return new ExecutionResult(output.toString(), judgeInfo);
    }

    /**
     * 清理Docker容器
     */
    private void cleanupContainer(DockerClient dockerClient, String containerId) {
        try {
            dockerClient.stopContainerCmd(containerId).exec();
            dockerClient.removeContainerCmd(containerId).exec();
            log.info("容器已停止并移除：{}", containerId);
        } catch (Exception e) {
            log.error("清理容器时出错", e);
        }
    }

    /**
     * 创建成功响应
     */
    private ExecuteCodeResponse createSuccessResponse(List<String> outputList, List<JudgeInfo> judgeInfoList) {
        ExecuteCodeResponse executeCodeResponse = new ExecuteCodeResponse();
        executeCodeResponse.setOutputList(outputList);
        executeCodeResponse.setJudgeInfoList(judgeInfoList);
        executeCodeResponse.setMessage("ACCEPTED");
        executeCodeResponse.setStatus(CodeSandBoxStatusEnums.ACCEPTED.getValue());
        return executeCodeResponse;
    }

    /**
     * 创建错误响应
     */
    private ExecuteCodeResponse getExecuteCodeResponse(Throwable e, CodeSandBoxStatusEnums boxStatusEnums) {
        ExecuteCodeResponse executeCodeResponse = new ExecuteCodeResponse();
        executeCodeResponse.setStatus(boxStatusEnums.getValue());
        executeCodeResponse.setMessage(e.getMessage());
        return executeCodeResponse;
    }

    /**
     * 执行结果内部类
     */
    private record ExecutionResult(String output, JudgeInfo judgeInfo) {}
}
