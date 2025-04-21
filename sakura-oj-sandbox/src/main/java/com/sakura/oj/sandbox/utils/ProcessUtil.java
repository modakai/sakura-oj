package com.sakura.oj.sandbox.utils;

import cn.hutool.core.io.IoUtil;
import com.sakura.oj.sandbox.model.ExecuteMessage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * 进程工具类
 */
public class ProcessUtil {

    /**
     * 获取执行信息
     * @param process 进程
     * @return 执行信息
     */
    public static ExecuteMessage getExecuteMessage(Process process) {
        ExecuteMessage executeMessage = new ExecuteMessage();

        try {
            // 3.2) 等待编译完成
            int exitCode = process.waitFor();
            executeMessage.setExitCode(exitCode);
            if (exitCode != 0) {
                System.out.println("执行失败");
                BufferedReader bufferedReader = IoUtil.getReader(new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8));
                String errorLine;
                StringBuilder outputSb = new StringBuilder();
                while ((errorLine = bufferedReader.readLine()) != null) {
                    outputSb.append(errorLine);
                }
                executeMessage.setErrorMessage(outputSb.toString());
                return executeMessage;
            }
            System.out.println("执行成功");
            // 获取执行成功的信息
            BufferedReader bufferedReader = IoUtil.getReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
            String line;
            StringBuilder outputSb = new StringBuilder();
            while ((line = bufferedReader.readLine()) != null) {
                outputSb.append(line);
            }
            executeMessage.setMessage(outputSb.toString());
            return executeMessage;
        } catch (IOException | InterruptedException e) {
            e.fillInStackTrace();
        }
        return executeMessage;
    }
}
