package com.sakura.oj.sandbox.server;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import com.sakura.oj.sandbox.CodeSandbox;
import com.sakura.oj.sandbox.constants.CommonConstant;
import com.sakura.oj.sandbox.model.ExecuteCodeRequest;
import com.sakura.oj.sandbox.model.ExecuteCodeResponse;
import com.sakura.oj.sandbox.model.ExecuteMessage;
import com.sakura.oj.sandbox.utils.ProcessUtil;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.List;

/**
 * Java代码沙箱
 */
public class JavaNativeCodeSandbox implements CodeSandbox {

    private static final String CODE_FILE_NAME = CommonConstant.GLOBAL_NAME + ".java";

    // 1) 拿到用户的工作目录
    private static final String GLOBAL_CODE_PATH = CommonConstant.GLOBAL_CODE_DIR;


    @Override
    public ExecuteCodeResponse executeCode(ExecuteCodeRequest executeCodeRequest) {

        // 2） 将用户代码写入到工作目录中
        long currentTimeMillis = System.currentTimeMillis();
        String userCodeParentPath = GLOBAL_CODE_PATH + File.separator + currentTimeMillis + File.separator + UUID.randomUUID();
        String userCodePath = userCodeParentPath + File.separator + CODE_FILE_NAME;
        // 用户代码文件
        File userCodeFile = FileUtil.writeString(executeCodeRequest.getCode(), userCodePath, StandardCharsets.UTF_8);

        // 3) 编译代码
        try {
            // 3.1) 编译代码 todo javac 如果出现编译错误，提示的中文提示符会乱码
            String compileCommand = String.format("javac -encoding utf-8 %s", userCodeFile.getAbsoluteFile());
            // 编译进程
            Process compileProcess = Runtime.getRuntime().exec(compileCommand);
            // 3.2) 等待编译完成
            int exitCode = compileProcess.waitFor();
            if (exitCode != 0) {
                ExecuteMessage executeMessage = ProcessUtil.getExecuteMessage(compileProcess);
                System.out.println(executeMessage);
                return null;
            }
            System.out.println("编译成功");
        } catch (IOException | InterruptedException e) {
            e.fillInStackTrace();
        }
        // 4) 运行代码
        List<String> inputList = executeCodeRequest.getInputList();
        for (String input : inputList) {
            String runCmd = String.format("java -Dfile.encoding=UTF-8 -cp %s Main", userCodeParentPath);
            try {
                // 运行进程
                Process runProcess = Runtime.getRuntime().exec(runCmd);
                // 这里选择交互式
                ExecuteMessage executeMessage = ProcessUtil.interactgetExecuteMessage(runProcess, input);
                System.out.println(executeMessage);
            } catch (IOException e) {
                e.fillInStackTrace();
            }
        }

        return null;
    }
}
