package com.sakura.oj.judge.codesandbox.model;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 判题信息
 */
@Data
public class JudgeInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 运行多少时间 单位ms
     */
    private Long time;
    /**
     * 运行使用了多少内存 单位kb
     */
    private Long memory;
    /**
     * 判题信息
     */
    private String message;

    /**
     * 失败用例列表，只有当提交失败时才有值
     */
    private List<Map<String, Object>> failedCases;
}
