package com.sakura.oj.controller;

import com.sakura.oj.common.BaseResponse;
import com.sakura.oj.common.ErrorCode;
import com.sakura.oj.common.ResultUtils;
import com.sakura.oj.exception.BusinessException;
import com.sakura.oj.model.dto.auth.AuthRequest;
import com.sakura.oj.model.vo.LoginUserVO;
import com.sakura.oj.service.AuthStrategy;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统认证接口
 * 负责系统的认证和注册
 *
 * @author Sakura
 */
@RestController
@RequestMapping("auth")
public class AuthController {

    // region 登录相关

    /**
     * 用户登录
     *
     * @param authRequest 认证请求数据
     * @return {@link LoginUserVO}
     */
    @PostMapping("/login")
    public BaseResponse<LoginUserVO> userLogin(@RequestBody AuthRequest authRequest) {
        if (authRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        LoginUserVO loginUserVO = AuthStrategy.login(authRequest);
        return ResultUtils.success(loginUserVO);
    }

}
