package com.sakura.oj.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sakura.oj.common.BaseResponse;
import com.sakura.oj.common.ErrorCode;
import com.sakura.oj.common.ResultUtils;
import com.sakura.oj.exception.ThrowUtils;
import com.sakura.oj.model.dto.problem.SolutionQueryRequest;
import com.sakura.oj.model.entity.ProblemSolution;
import com.sakura.oj.model.entity.User;
import com.sakura.oj.model.vo.ProblemSolutionVo;
import com.sakura.oj.service.ProblemSolutionService;
import com.sakura.oj.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 题目题解接口
 *
 * @author sakura
 */
@RestController
@RequestMapping("/problem/solution")
@Slf4j
@RequiredArgsConstructor
public class ProblemSolutionController {

    private final ProblemSolutionService problemSolutionService;

    private final UserService userService;

    /**
     * 分页获取题目列表（封装类）
     *
     * @param solutionQueryRequest {@link SolutionQueryRequest}
     * @param request              请求
     * @return {@link BaseResponse}<{@link Page<ProblemSolution>}>
     */
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<ProblemSolutionVo>> listProblemVOByPage(@RequestBody SolutionQueryRequest solutionQueryRequest,
                                                                     HttpServletRequest request) {
        long current = solutionQueryRequest.getCurrent();
        long size = solutionQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);

        // 创建分页对象
        Page<ProblemSolutionVo> page = new Page<>(current, size);

        // 使用综合查询，直接在SQL中处理所有条件（包括标签条件）
        Page<ProblemSolutionVo> problemPage = problemSolutionService.listProblemSolutionVoByPage(solutionQueryRequest, page);

        // 封装用户信息
        List<Long> userIds = problemPage.getRecords().stream().map(ProblemSolutionVo::getUserId).toList();

        if (userIds.isEmpty()) {
            return ResultUtils.success(problemPage);
        }

        List<User> users = userService.listByIds(userIds);
        Map<Long, User> userMap = users.stream().collect(Collectors.toMap(User::getId, user -> user));
        problemPage.getRecords().forEach(problemSolutionVo -> {
            User user = userMap.get(problemSolutionVo.getUserId());
            if (user != null) {
                problemSolutionVo.setUsername(user.getUserName());
                problemSolutionVo.setAvatar(user.getUserAvatar());
            }
        });

        return ResultUtils.success(problemPage);
    }

}
