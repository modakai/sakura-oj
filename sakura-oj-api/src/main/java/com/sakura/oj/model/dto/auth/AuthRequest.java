package com.sakura.oj.model.dto.auth;

import lombok.Data;

import java.io.Serializable;

/**
 * 系统认证请求类
 */
@Data
public class AuthRequest implements Serializable {

    /**
     * 认证类型
     */
    private String authType;
    /**
     * 认证数据
     */
    private String data;

}
