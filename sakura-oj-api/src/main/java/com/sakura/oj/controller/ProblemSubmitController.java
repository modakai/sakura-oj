package com.sakura.oj.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sakura.oj.annotation.AuthCheck;
import com.sakura.oj.common.BaseResponse;
import com.sakura.oj.common.ErrorCode;
import com.sakura.oj.common.ResultUtils;
import com.sakura.oj.constant.UserConstant;
import com.sakura.oj.exception.ThrowUtils;
import com.sakura.oj.judge.JudgeService;
import com.sakura.oj.judge.model.JudgeResponse;
import com.sakura.oj.model.dto.problem.ProblemQueryRequest;
import com.sakura.oj.model.dto.problem.ProblemSubmitRequest;
import com.sakura.oj.model.dto.submit.SubmitQueryRequest;
import com.sakura.oj.model.entity.ProblemSubmit;
import com.sakura.oj.model.vo.LoginUserVO;
import com.sakura.oj.model.vo.ProblemSubmitVo;
import com.sakura.oj.model.vo.SubmitVo;
import com.sakura.oj.service.ProblemSubmitService;
import com.sakura.oj.utils.UserHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 题目提交接口
 *
 * @author sakura
 */
@RequestMapping("problem")
@RestController
public class ProblemSubmitController {

    @Resource
    private ProblemSubmitService problemSubmitService;
    @Resource
    private JudgeService judgeService;

    /**
     * 提交题目
     *
     * @param form {@link ProblemSubmitRequest}
     * @return 提交记录id
     */
    @PostMapping("submit")
    public BaseResponse<Long> doProblemSubmit(@RequestBody ProblemSubmitRequest form) {
        LoginUserVO loginUser = UserHolder.getUser();
        Long userId = loginUser.getId();
        Long submitId = problemSubmitService.doProblemSubmit(userId, form);
        List<JudgeResponse> judge = judgeService.judge(submitId);
        return ResultUtils.success(submitId);
    }

    /**
     * 分页获取提交列表（仅管理员可用）
     *
     * @param problemQueryRequest {@link ProblemQueryRequest}
     * @return {@link BaseResponse}<{@link Page<ProblemSubmit>}>
     */
    @PostMapping("submit/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<ProblemSubmitVo>> listProblemByPage(@RequestBody SubmitQueryRequest problemQueryRequest) {
        long current = problemQueryRequest.getCurrent();
        long size = problemQueryRequest.getPageSize();
        // 查询数据库
        Page<ProblemSubmit> problemPage = problemSubmitService.page(new Page<>(current, size),
                problemSubmitService.getQueryWrapper(problemQueryRequest));
        return ResultUtils.success(problemSubmitService.getProblemSubmitVOPage(problemPage));
    }


    /**
     * 分页获取自己的提交列表
     *
     * @param submitQueryRequest {@link SubmitQueryRequest}
     * @return {@link BaseResponse}<{@link Page<SubmitVo>}>
     */
    @PostMapping("submit/my/list/page")
    public BaseResponse<Page<SubmitVo>> listProblemVOByPage(@RequestBody @Validated SubmitQueryRequest submitQueryRequest) {
        long current = submitQueryRequest.getCurrent();
        long size = submitQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);

        // 创建分页对象
        Page<ProblemSubmit> page = new Page<>(current, size);

        // 获取封装类
        return ResultUtils.success(problemSubmitService.searchSubmitPageVo(page, submitQueryRequest));
    }

}
