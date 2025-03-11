package com.sakura.oj.service.impl;

import cn.hutool.json.JSONException;
import cn.hutool.json.JSONUtil;
import com.sakura.oj.common.ErrorCode;
import com.sakura.oj.exception.BusinessException;
import com.sakura.oj.model.dto.auth.AuthRequest;
import com.sakura.oj.model.dto.user.UserLoginRequest;
import com.sakura.oj.model.vo.LoginUserVO;
import com.sakura.oj.service.AuthStrategy;
import com.sakura.oj.service.UserService;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 账号密码认证策略
 *
 * @author sakura
 */
@Service(AuthStrategy.AUTH_BASE_KEY + "password")
public class PasswordAuthStrategy implements AuthStrategy {

    @Resource
    private UserService userService;

    public static void main(String[] args) {
        AuthRequest authRequest = new AuthRequest();
        UserLoginRequest userLoginRequest = new UserLoginRequest();
        userLoginRequest.setUserAccount("admin");
        userLoginRequest.setUserPassword("k01225.k");
        authRequest.setData(JSONUtil.toJsonStr(userLoginRequest));
        authRequest.setAuthType("password");
        System.out.println(JSONUtil.toJsonStr(authRequest));
    }

    @Override
    public LoginUserVO login(String data) {
        // 1. 解析data  会出现解析异常
        UserLoginRequest userLoginRequest = null;
        try {
            userLoginRequest = JSONUtil.toBean(data, UserLoginRequest.class);
        } catch (JSONException e) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        if (ObjectUtils.isEmpty(userLoginRequest)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数未传递");
        }
        String userAccount = userLoginRequest.getUserAccount();
        String userPassword = userLoginRequest.getUserPassword();

        if (StringUtils.isAnyBlank(userAccount, userPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数未传递");
        }
        // 2. 获取请求上下文 todo 如果后期使用redis缓存登录信息，可以将这里删除
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求上下文未找到");
        }
        HttpServletRequest request = attributes.getRequest();
        return userService.userLogin(userAccount, userPassword, request);
    }
}
