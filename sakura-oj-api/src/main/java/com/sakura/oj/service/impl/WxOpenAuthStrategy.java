package com.sakura.oj.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.sakura.oj.common.ErrorCode;
import com.sakura.oj.config.WxOpenConfig;
import com.sakura.oj.exception.BusinessException;
import com.sakura.oj.model.vo.LoginUserVO;
import com.sakura.oj.service.AuthStrategy;
import com.sakura.oj.service.UserService;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.mp.api.WxMpService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 微信开放平台认证策略
 *
 * @author sakura
 */
@Slf4j
@Service(AuthStrategy.AUTH_BASE_KEY + "wx_open")
public class WxOpenAuthStrategy implements AuthStrategy {

    @Resource
    private WxOpenConfig wxOpenConfig;

    @Resource
    private UserService userService;

    @Override
    public LoginUserVO login(String data) {
        // 1. 解析
        JSONObject jsonObject = JSONUtil.parseObj(data);
        String code = jsonObject.get("code", String.class);
        if (StringUtils.isAnyBlank(code)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数未传递");
        }
        WxOAuth2AccessToken accessToken;
        try {
            WxMpService wxService = wxOpenConfig.getWxMpService();
            accessToken = wxService.getOAuth2Service().getAccessToken(code);
            WxOAuth2UserInfo userInfo = wxService.getOAuth2Service().getUserInfo(accessToken, code);
            String unionId = userInfo.getUnionId();
            String mpOpenId = userInfo.getOpenid();
            if (StringUtils.isAnyBlank(unionId, mpOpenId)) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "登录失败，系统错误");
            }
            // 2. 获取请求上下文 todo 如果后期使用redis缓存登录信息，可以将这里删除
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求上下文未找到");
            }
            HttpServletRequest request = attributes.getRequest();
            return userService.userLoginByMpOpen(userInfo, request);
        } catch (Exception e) {
            log.error("userLoginByWxOpen error", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "登录失败，系统错误");
        }
    }
}
