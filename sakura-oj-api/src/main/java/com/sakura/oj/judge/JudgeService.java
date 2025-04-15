package com.sakura.oj.judge;

import com.sakura.oj.judge.model.JudgeResponse;

import java.util.List;

/**
 * 判题服务接口
 *
 * @author Sakura
 */
public interface JudgeService {

    /**
     * 判题服务
     *
     * @param submitId 题目提交的id
     * @return 每个用例的响应结果
     */
    List<JudgeResponse> judge(Long submitId);
}
