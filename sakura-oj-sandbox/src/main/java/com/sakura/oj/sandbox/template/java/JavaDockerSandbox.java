package com.sakura.oj.sandbox.template.java;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.StrUtil;
import cn.hutool.dfa.WordTree;
import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.CreateContainerCmd;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.command.ExecCreateCmdResponse;
import com.github.dockerjava.api.model.Bind;
import com.github.dockerjava.api.model.Capability;
import com.github.dockerjava.api.model.HostConfig;
import com.github.dockerjava.api.model.Volume;
import com.github.dockerjava.core.DockerClientBuilder;
import com.github.dockerjava.httpclient5.ApacheDockerHttpClient;
import com.sakura.oj.sandbox.constants.CommonConstant;
import com.sakura.oj.sandbox.constants.JudgeConstant;
import com.sakura.oj.sandbox.template.AbstractCodeSandbox;
import com.sakura.oj.sandbox.utils.DockerExecuteCallback;
import com.sakura.oj.sandbox.utils.DockerMemoryUtils;
import com.sakura.oj.sandbox.utils.ProcessUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Java语言的Docker沙箱实现
 */
@Slf4j
@Component
public class JavaDockerSandbox extends AbstractCodeSandbox {

    // 配置项
    private static final String DOCKER_IMAGE = "openjdk:17-slim";
    private static final int EXECUTE_TIMEOUT_SECONDS = 30;
    private static final long MEMORY_LIMIT = 512 * 1024 * 1024L; // 512MB

    // 文件配置
    private static final String CODE_FILE_NAME = "Main.java";
    private static final String GLOBAL_CODE_PATH = CommonConstant.GLOBAL_CODE_DIR;
    private static final String[] COMPILE_CMD = {"javac", "-encoding", "utf-8"};
    private static final String[] RUN_CMD = {"java", "-cp", "/home/user/code", "Main"};

    // 安全配置
    private static final List<String> BLACK_LIST = Arrays.asList("Files", "exec", "Runtime", "ProcessBuilder");
    private static final WordTree WORD_TREE;
    
    static {
        WORD_TREE = new WordTree();
        WORD_TREE.addWords(BLACK_LIST);
    }

    @Override
    protected boolean isCodeDangerous(String code) {
        return WORD_TREE.isMatch(code);
    }

    @Override
    protected String prepareWorkDirectory() {
        String workDir = GLOBAL_CODE_PATH + File.separator + System.currentTimeMillis() + File.separator + UUID.randomUUID();
        FileUtil.mkdir(workDir);
        return workDir;
    }

    @Override
    protected List<File> saveCodeToFile(String code, String workDir) {
        String codePath = workDir + File.separator + CODE_FILE_NAME;
        File codeFile = FileUtil.writeString(code, codePath, StandardCharsets.UTF_8);
        return List.of(codeFile);
    }

    @Override
    protected boolean needCompile() {
        return true; // Java需要编译
    }

    @Override
    protected void compileCode(List<File> codeFiles, String workDir) throws Exception {
        if (codeFiles.isEmpty()) {
            throw new RuntimeException("代码文件不存在");
        }
        
        File javaFile = codeFiles.get(0);
        
        // 构建编译命令
        String[] compileCommand = new String[COMPILE_CMD.length + 1];
        System.arraycopy(COMPILE_CMD, 0, compileCommand, 0, COMPILE_CMD.length);
        compileCommand[COMPILE_CMD.length] = javaFile.getAbsolutePath();
        
        // 执行编译
        Process compileProcess = Runtime.getRuntime().exec(compileCommand);
        com.sakura.oj.sandbox.model.ExecuteMessage message = ProcessUtil.getExecuteMessage(compileProcess);
        
        if (JudgeConstant.NORMAL_EXIT_CODE != message.getExitCode()) {
            throw new RuntimeException(message.getMessage() != null ? message.getMessage() : "编译失败，未知错误");
        }
        
        log.info("Java代码编译成功: {}", javaFile.getName());
    }

    @Override
    protected ExecutionResult runCode(List<File> codeFiles, String workDir, String input) throws Exception {
        DockerClient dockerClient = createDockerClient();
        
        try {
            // 创建并启动容器
            String containerId = createAndStartContainer(dockerClient, workDir);
            
            try {
                // 在容器中执行代码
                return executeInContainer(dockerClient, containerId, input);
            } finally {
                // 清理容器
                cleanupContainer(dockerClient, containerId);
            }
        } finally {
            try {
                dockerClient.close();
            } catch (IOException e) {
                log.warn("关闭Docker客户端时出错", e);
            }
        }
    }

    @Override
    protected void cleanupResources(String workDir) {
        try {
            if (FileUtil.exist(workDir)) {
                FileUtil.del(workDir);
                log.info("清理工作目录: {}", workDir);
            }
        } catch (Exception e) {
            log.warn("清理资源时出错", e);
        }
    }
    
    /**
     * 创建Docker客户端
     */
    private DockerClient createDockerClient() {
        ApacheDockerHttpClient httpClient;
        
        String osName = System.getProperty("os.name").toLowerCase();
        if (osName.contains("windows")) {
            httpClient = new ApacheDockerHttpClient.Builder()
                    .dockerHost(URI.create("npipe:////./pipe/docker_engine"))
                    .build();
        } else {
            httpClient = new ApacheDockerHttpClient.Builder()
                    .dockerHost(URI.create("unix:///var/run/docker.sock"))
                    .build();
        }
        
        return DockerClientBuilder.getInstance().withDockerHttpClient(httpClient).build();
    }
    
    /**
     * 创建并启动Docker容器
     */
    private String createAndStartContainer(DockerClient dockerClient, String codeDirPath) {
        // 创建容器配置
        CreateContainerCmd containerCmd = dockerClient.createContainerCmd(DOCKER_IMAGE);
        HostConfig hostConfig = new HostConfig();
        
        // 设置资源限制
        hostConfig.withMemory(MEMORY_LIMIT);
        hostConfig.withCpuCount(1L);
        hostConfig.withCapAdd(Capability.SYS_PTRACE);
        hostConfig.withBinds(new Bind(codeDirPath, new Volume("/home/user/code")));
        
        // 启用内存使用量统计
        hostConfig.withMemorySwappiness(0L);
        hostConfig.withOomKillDisable(true);
        
        // 创建容器
        CreateContainerResponse createContainerResponse = containerCmd
                .withHostConfig(hostConfig)
                .withName("java-sandbox-" + UUID.fastUUID())
                .withEnv("TERM=xterm")
                .withAttachStdin(true)
                .withAttachStderr(true)
                .withAttachStdout(true)
                .withTty(true)
                .withNetworkDisabled(true) // 禁用网络访问
                .exec();
        
        String containerId = createContainerResponse.getId();
        log.info("创建容器成功: {}", containerId);
        
        // 启动容器
        dockerClient.startContainerCmd(containerId).exec();
        
        return containerId;
    }
    
    /**
     * 在容器中执行代码
     */
    private ExecutionResult executeInContainer(DockerClient dockerClient, String containerId, String input) throws InterruptedException, IOException {
        // 准备输入
        String[] inputArgs = input.split(" ");
        String formattedInput = StrUtil.join("\r\n", (Object) inputArgs) + "\r\n";
        log.info("执行输入: {}", formattedInput);
        
        // 创建命令
        ExecCreateCmdResponse execCmd = dockerClient.execCreateCmd(containerId)
                .withCmd(RUN_CMD)
                .withAttachStdin(true)
                .withAttachStdout(true)
                .withAttachStderr(true)
                .exec();
        
        // 存储输出
        StringBuilder output = new StringBuilder();
        StringBuilder error = new StringBuilder();
        
        // 执行命令
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(formattedInput.getBytes())) {
            dockerClient.execStartCmd(execCmd.getId())
                    .withStdIn(inputStream)
                    .exec(new DockerExecuteCallback(output, error))
                    .awaitCompletion(EXECUTE_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        }
        
        // 获取内存使用情况
        long memoryUsageKb = DockerMemoryUtils.getMemoryUsageSingle(dockerClient, containerId);
        log.info("执行完成，内存使用: {}KB", memoryUsageKb);
        
        return new ExecutionResult(output.toString(), error.toString(), memoryUsageKb);
    }
    
    /**
     * 清理容器
     */
    private void cleanupContainer(DockerClient dockerClient, String containerId) {
        try {
            dockerClient.stopContainerCmd(containerId).exec();
            dockerClient.removeContainerCmd(containerId).exec();
            log.info("容器已停止并移除: {}", containerId);
        } catch (Exception e) {
            log.error("清理容器失败: {}", e.getMessage());
        }
    }
} 