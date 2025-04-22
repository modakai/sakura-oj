package com.sakura.oj.sandbox.server;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.StrUtil;
import cn.hutool.dfa.WordTree;
import com.sakura.oj.sandbox.CodeSandbox;
import com.sakura.oj.sandbox.constants.CommonConstant;
import com.sakura.oj.sandbox.constants.JudgeConstant;
import com.sakura.oj.sandbox.enums.CodeSandBoxStatusEnums;
import com.sakura.oj.sandbox.model.ExecuteCodeRequest;
import com.sakura.oj.sandbox.model.ExecuteCodeResponse;
import com.sakura.oj.sandbox.model.ExecuteMessage;
import com.sakura.oj.sandbox.model.JudgeInfo;
import com.sakura.oj.sandbox.utils.ProcessUtil;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Java代码沙箱
 */
@Slf4j
public class JavaNativeCodeSandbox implements CodeSandbox {

    // 代码文件目录
    private static final String CODE_FILE_NAME = CommonConstant.GLOBAL_NAME + ".java";

    // 运行Java命令
    private static final String RUN_CMD = "java -Dfile.encoding=UTF-8 -cp %s Main";
    // 编译Java命令
    private static final String COMPILE_CMD = "javac -encoding utf-8 %s";

    // 1) 拿到用户的工作目录
    private static final String GLOBAL_CODE_PATH = CommonConstant.GLOBAL_CODE_DIR;

    // 敏感词
    private static final List<String> blackList = List.of("Files", "exec", "Runtime");

    private static final WordTree WORD_TREE;

    static {
        // 初始化字典树
        WORD_TREE = new WordTree();
        WORD_TREE.addWords(blackList);
    }

    @Override
    public ExecuteCodeResponse executeCode(ExecuteCodeRequest executeCodeRequest) {

        // 检查代码 是否存在敏感词
        if (WORD_TREE.isMatch(executeCodeRequest.getCode())) {
            return getExecuteCodeResponse(new RuntimeException("代码中包含敏感词"), CodeSandBoxStatusEnums.DANGEROUS_CODE);
        }

        // 2） 将用户代码写入到工作目录中
        long currentTimeMillis = System.currentTimeMillis();
        String userCodeParentPath = GLOBAL_CODE_PATH + File.separator + currentTimeMillis + File.separator + UUID.randomUUID();
        String userCodePath = userCodeParentPath + File.separator + CODE_FILE_NAME;
        // 用户代码文件
        File userCodeFile = FileUtil.writeString(executeCodeRequest.getCode(), userCodePath, StandardCharsets.UTF_8);


        // 3) 编译代码
        try {
            // 3.1) 编译代码
            String compileCommand = String.format(COMPILE_CMD, userCodeFile.getAbsoluteFile());
            // 编译进程
            Process compileProcess = Runtime.getRuntime().exec(compileCommand);
            ExecuteMessage executeMessage = ProcessUtil.getExecuteMessage(compileProcess);
            if (JudgeConstant.NORMAL_EXIT_CODE != executeMessage.getExitCode()) {
                return getExecuteCodeResponse(new RuntimeException(executeMessage.getMessage()), CodeSandBoxStatusEnums.COMPILE_FAILED);
            }
            log.info("编译成功");
        } catch (IOException e) {
            // 处理编译错误
           return getExecuteCodeResponse(e, CodeSandBoxStatusEnums.COMPILE_FAILED);
        }
        // 4) 运行代码
        List<String> inputList = executeCodeRequest.getInputList();
        List<ExecuteMessage> executeMessageList = new ArrayList<>();
        for (String input : inputList) {
            String runCmd = String.format(RUN_CMD, userCodeParentPath);
            try {
                // 运行进程
                Process runProcess = Runtime.getRuntime().exec(runCmd);
                // 这里选择交互式
                ExecuteMessage executeMessage = ProcessUtil.interactgetExecuteMessage(runProcess, input);
                executeMessageList.add(executeMessage);
            } catch (IOException e) {
                return getExecuteCodeResponse(e, CodeSandBoxStatusEnums.RUNTIME_ERROR);
            }
        }

        // 5）整理输出
        ExecuteCodeResponse executeCodeResponse = new ExecuteCodeResponse();
        List<String> outputList = new ArrayList<>(inputList.size());
        List<JudgeInfo> judgeInfoList = new ArrayList<>(inputList.size());
        for (ExecuteMessage executeMessage : executeMessageList) {
            String errorMessage = executeMessage.getErrorMessage();
            JudgeInfo judgeInfo = new JudgeInfo();
            if (StrUtil.isNotBlank(errorMessage)) {
                executeCodeResponse.setMessage(errorMessage);
                executeCodeResponse.setStatus(CodeSandBoxStatusEnums.FAILED.getValue());
                judgeInfo.setTime(JudgeConstant.TIME_OUT); // -1 表示执行超时
                judgeInfo.setMemory(JudgeConstant.MEMORY_OUT); // -1 表示内存溢出
                break;
            }

            judgeInfo.setTime(executeMessage.getTime()); // 从执行信息中获取对应消耗的内存
            judgeInfo.setMemory(executeMessage.getMemory()); // 从执行信息中获取对应消耗的时间
            judgeInfoList.add(judgeInfo);
            outputList.add(executeMessage.getMessage());
        }
        if (outputList.size() == inputList.size()) {
            executeCodeResponse.setStatus(CodeSandBoxStatusEnums.ACCEPTED.getValue());
        }
        executeCodeResponse.setMessage("ACCEPTED");
        executeCodeResponse.setOutputList(outputList);
        executeCodeResponse.setJudgeInfoList(judgeInfoList);

        return executeCodeResponse;
    }

    private ExecuteCodeResponse getExecuteCodeResponse(Throwable e, CodeSandBoxStatusEnums boxStatusEnums) {
        ExecuteCodeResponse executeCodeResponse = new ExecuteCodeResponse();
        executeCodeResponse.setStatus(boxStatusEnums.getValue());
        executeCodeResponse.setMessage(e.getMessage());
        return executeCodeResponse;
    }
}
