package com.sakura.oj.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 最近通过题目信息 VO
 */
@Data
public class RecentPassVo {

    /**
     * 提交记录ID
     */
    private Long submissionId;

    /**
     * 题目ID
     */
    private Long problemId;

    /**
     * 题目标题
     */
    private String title;

    /**
     * 通过时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date passTime;
} 