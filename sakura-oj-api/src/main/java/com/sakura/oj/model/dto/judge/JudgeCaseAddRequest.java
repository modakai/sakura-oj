package com.sakura.oj.model.dto.judge;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 题目用例添加参数
 *
 * @author Sakura
 */
@Data
public class JudgeCaseAddRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 输入用例
     */
    private String input;

    /**
     * 输出用例
     */
    private String output;
}
