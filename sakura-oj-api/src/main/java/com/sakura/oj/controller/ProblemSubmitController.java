package com.sakura.oj.controller;

import com.sakura.oj.common.BaseResponse;
import com.sakura.oj.common.ResultUtils;
import com.sakura.oj.model.dto.problem.ProblemSubmitRequest;
import com.sakura.oj.model.entity.User;
import com.sakura.oj.service.ProblemSubmitService;
import com.sakura.oj.service.UserService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 题目提交接口
 *
 * @author sakura
 */
//@RequestMapping("problem_submit")
@RestController
public class ProblemSubmitController {

    @Resource
    private ProblemSubmitService problemSubmitService;
    @Resource
    private UserService userService;

    /**
     * 提交题目
     *
     * @param form {@link ProblemSubmitRequest}
     * @return 提交记录id
     */
    @PostMapping("problem/submit")
    public BaseResponse<Long> doProblemSubmit(@RequestBody ProblemSubmitRequest form, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        Long userId = loginUser.getId();
        return ResultUtils.success(problemSubmitService.doProblemSubmit(userId, form));
    }
}
