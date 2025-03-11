package com.sakura.oj.model.enums;

import com.sakura.oj.common.ErrorCode;
import com.sakura.oj.exception.BusinessException;
import lombok.Getter;

/**
 * 系统认证方式
 */
@Getter
public enum AuthTypeEnum {

    PASSWORD("password", "账号密码"), WX_OPEN("wx_open", "微信开放平台");
    /**
     * 枚举值
     */
    private final String value;
    /**
     * 描述
     */
    private final String desc;

    AuthTypeEnum(String value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    /**
     * 校验传入的value是否存在，如果存在就返回AuthTypeEnum枚举值，如果不存在就抛出异常
     *
     * @param value 枚举值
     * @return 枚举对象
     */
    public static AuthTypeEnum getEnumByValue(String value) {
        if (value == null || value.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请选择认证方式");
        }

        for (AuthTypeEnum anEnum : AuthTypeEnum.values()) {
            if (anEnum.value.equals(value)) {
                return anEnum;
            }
        }

        throw new BusinessException(ErrorCode.PARAMS_ERROR, "该认证方式系统暂未开放");
    }

    @Override
    public String toString() {
        return getValue();
    }
}
