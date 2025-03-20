package com.sakura.oj.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sakura.oj.model.dto.judge.JudgeCaseAddRequest;
import com.sakura.oj.model.entity.ProblemJudgeCase;

import java.util.List;

public interface ProblemJudgeCaseService extends IService<ProblemJudgeCase> {

    /**
     * 批量添加题目用例
     *
     * @param judgeCaseList 用例列表
     * @param problemId     题目id
     */
    void saveBatch(List<JudgeCaseAddRequest> judgeCaseList, Long problemId);
}
