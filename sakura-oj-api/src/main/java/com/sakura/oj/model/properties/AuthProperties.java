package com.sakura.oj.model.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 认证配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "auth")
public class AuthProperties {

    /**
     * token名称
     */
    private String name;

    /**
     * token有效期
     */
    private Long time;

    /**
     * token有效期单位
     */
    private TimeUnit unit;
}
