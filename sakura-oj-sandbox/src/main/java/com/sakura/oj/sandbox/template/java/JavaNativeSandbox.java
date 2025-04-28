package com.sakura.oj.sandbox.template.java;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.StrUtil;
import cn.hutool.dfa.WordTree;
import com.sakura.oj.sandbox.constants.CommonConstant;
import com.sakura.oj.sandbox.constants.JudgeConstant;
import com.sakura.oj.sandbox.model.ExecuteMessage;
import com.sakura.oj.sandbox.template.AbstractCodeSandbox;
import com.sakura.oj.sandbox.utils.ProcessUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * Java语言的原生沙箱实现
 */
@Slf4j
@Component
public class JavaNativeSandbox extends AbstractCodeSandbox {

    // 文件配置
    private static final String CODE_FILE_NAME = "Main.java";
    private static final String GLOBAL_CODE_PATH = CommonConstant.GLOBAL_CODE_DIR;
    private static final String COMPILE_CMD = "javac -encoding utf-8 %s";
    private static final String RUN_CMD = "java -Dfile.encoding=UTF-8 -cp %s Main";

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
        String compileCommand = String.format(COMPILE_CMD, javaFile.getAbsolutePath());
        
        // 执行编译
        Process compileProcess = Runtime.getRuntime().exec(compileCommand);
        ExecuteMessage message = ProcessUtil.getExecuteMessage(compileProcess);
        
        if (JudgeConstant.NORMAL_EXIT_CODE != message.getExitCode()) {
            throw new RuntimeException(message.getMessage() != null ? message.getMessage() : "编译失败，未知错误");
        }
        
        log.info("Java代码编译成功: {}", javaFile.getName());
    }

    @Override
    protected ExecutionResult runCode(List<File> codeFiles, String workDir, String input) throws Exception {
        String runCommand = String.format(RUN_CMD, workDir);
        
        // 启动Java进程
        Process process = Runtime.getRuntime().exec(runCommand);
        
        // 使用工具类执行并获取结果
        ExecuteMessage message = ProcessUtil.interactgetExecuteMessage(process, input);
        
        long memoryUsage = message.getMemory() != null ? message.getMemory() : 0L;
        
        // 检查执行结果
        if (JudgeConstant.NORMAL_EXIT_CODE != message.getExitCode()) {
            return new ExecutionResult("", message.getErrorMessage(), memoryUsage);
        }
        
        return new ExecutionResult(message.getMessage(), "", memoryUsage);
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
} 