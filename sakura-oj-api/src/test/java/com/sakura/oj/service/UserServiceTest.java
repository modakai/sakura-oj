package com.sakura.oj.service;

import cn.hutool.json.JSONUtil;
import com.sakura.oj.model.dto.auth.AuthRequest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

/**
 * 用户服务测试
 */
@SpringBootTest
public class UserServiceTest {

    private static final Logger log = LoggerFactory.getLogger(UserServiceTest.class);
    @Resource
    private UserService userService;

    @Test
    void testLoginData() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setAuthType("password");
        authRequest.setData("{\"userAccount\":\"yupi\",\"userPassword\":\"12345678\"}");
        log.info(JSONUtil.toJsonStr(authRequest));
    }

    @Test
    void userRegister() {
        String userAccount = "yupi";
        String userPassword = "";
        String checkPassword = "123456";
        try {
            long result = userService.userRegister(userAccount, userPassword, checkPassword);
            Assertions.assertEquals(-1, result);
            userAccount = "yu";
            result = userService.userRegister(userAccount, userPassword, checkPassword);
            Assertions.assertEquals(-1, result);
        } catch (Exception e) {

        }
    }
}
