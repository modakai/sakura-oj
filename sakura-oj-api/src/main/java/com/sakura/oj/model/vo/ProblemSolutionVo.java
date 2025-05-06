package com.sakura.oj.model.vo;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 题解表
 *
 * @TableName problem_solution
 */
@TableName(value = "problem_solution")
@Data
public class ProblemSolutionVo {

    /**
     * id
     */
    private Long id;

    /**
     * 题目 id
     */
    private Long problemId;

    /**
     * 提交用户
     */
    private Long userId;

    /**
     * 用户昵称
     */
    private String username;

    /**
     * 用户头像
     */
    private String avatar;


    /**
     * 题解标题
     */
    private String title;

    /**
     * 题解内容
     */
    private String content;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}