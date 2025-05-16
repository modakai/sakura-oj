package com.sakura.oj.model.vo;

import lombok.Data;

@Data
public class RecentlySolutionVo {

    /**
     * id
     */
    private Long id;
    /**
     * 题解标题
     */
    private String title;
    /**
     * 浏览量
     */
    private Integer views;
}
