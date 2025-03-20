package com.sakura.oj.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sakura.oj.model.dto.problem.ProblemSubmitRequest;
import com.sakura.oj.model.entity.ProblemSubmit;

/**
 * @author Sakura
 * @description 针对表【problem_submit(题目提交表)】的数据库操作Service
 * @createDate 2025-03-19 20:27:42
 */
public interface ProblemSubmitService extends IService<ProblemSubmit> {

    /**
     * 提交题目
     *
     * @param form 提交表单
     * @return 记录的id
     */
    Long doProblemSubmit(Long userId, ProblemSubmitRequest form);
}
