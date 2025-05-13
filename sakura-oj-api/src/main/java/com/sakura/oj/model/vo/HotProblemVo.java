package com.sakura.oj.model.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 热门题目
 */
@Data
@Accessors(chain = true)
public class HotProblemVo implements Serializable {

    /**
     * 题目id
     */
    private Long problemId;
    /**
     * 标题
     */
    private String title;
    /**
     * 提交次数
     */
    private Integer submitNum;
    /**
     * 通过次数
     */
    private Integer acceptedNum;
    /**
     * 标签列表
     */
    private String tags;
    /**
     * 难度
     */
    private String difficulty;
}
