package com.sakura.oj.model.dto.submit;

import lombok.Data;

import java.io.Serializable;

/**
 * 每日提交统计查询
 */
@Data
public class DailySubmitStatQuery implements Serializable {

    /**
     * 时间段
     * period = pastYear or 2024 or 2023   pastYear代表过去一年
     */
    private String period;
    /**
     * 开启时间 格式YYYY-MM-DD
     */
    private String startDate;
    /**
     * 结束时间 格式YYYY-MM-DD
     */
    private String endDate;
}
