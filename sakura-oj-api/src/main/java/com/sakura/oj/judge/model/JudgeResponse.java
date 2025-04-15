package com.sakura.oj.judge.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 判题返回结果的响应
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JudgeResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 结果状态
     */
    private String status;
    /**
     * 结果信息
     */
    private String message;
}
