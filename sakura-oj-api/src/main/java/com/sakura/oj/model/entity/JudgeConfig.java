package com.sakura.oj.model.entity;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 判题配置
 */
@Data
public class JudgeConfig implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 运行多少时间 单位ms
     */
    private Long time_limit;

    /**
     * 运行使用了多少内存 单位kb
     */
    private Long memory_limit;

}
