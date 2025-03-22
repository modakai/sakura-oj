package com.sakura.oj.controller;

import com.sakura.oj.common.BaseResponse;
import com.sakura.oj.common.ResultUtils;
import com.sakura.oj.model.dto.problem.ProblemSubmitRequest;
import com.sakura.oj.model.vo.LoginUserVO;
import com.sakura.oj.service.ProblemSubmitService;
import com.sakura.oj.utils.UserHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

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

    /**
     * 提交题目
     *
     * @param form {@link ProblemSubmitRequest}
     * @return 提交记录id
     */
    @PostMapping("problem/submit")
    public BaseResponse<Long> doProblemSubmit(@RequestBody ProblemSubmitRequest form) {
        LoginUserVO loginUser = UserHolder.getUser();
        Long userId = loginUser.getId();
        return ResultUtils.success(problemSubmitService.doProblemSubmit(userId, form));
    }
}
