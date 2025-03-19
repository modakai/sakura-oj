package com.sakura.oj.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 题目测试用例表
 *
 * @TableName problem_judge_case
 */
@TableName(value = "problem_judge_case")
@Data
public class ProblemJudgeCase {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 题目id
     */
    private Long problemId;

    /**
     * 输入用例
     */
    private String input;

    /**
     * 输出用例
     */
    private String output;
}