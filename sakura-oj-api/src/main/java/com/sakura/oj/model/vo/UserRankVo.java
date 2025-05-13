package com.sakura.oj.model.vo;

import lombok.Data;

/**
 * 用户排名
 */
@Data
public class UserRankVo {
    private Long userId;
    private String username;
    private Integer submitCount;
    private Integer rank;
    private Integer score;
}
