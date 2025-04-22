package com.sakura.oj.sandbox.model;

import lombok.Data;

/**
 * 获取进程执行结果
 * @author sakura
 */
@Data
public class ExecuteMessage {
    private int exitCode;
    private String message;
    private String errorMessage;
    private Long time;
    private Long memory;
}
