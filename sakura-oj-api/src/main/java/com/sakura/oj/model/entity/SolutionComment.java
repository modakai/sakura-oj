package com.sakura.oj.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 题目题解表
 *
 * @TableName solution_comment
 */
@TableName(value = "solution_comment")
@Data
public class SolutionComment {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 父级id
     */
    private Long parentId;

    /**
     * 题目 id
     */
    private Long solutionId;

    /**
     * 评论用户
     */
    private Long userId;

    /**
     * 被回复用户id
     */
    private Long replyUserId;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}