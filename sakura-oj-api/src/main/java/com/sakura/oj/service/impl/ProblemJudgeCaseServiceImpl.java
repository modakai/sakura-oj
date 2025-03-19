package com.sakura.oj.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sakura.oj.mapper.ProblemJudgeCaseMapper;
import com.sakura.oj.model.entity.ProblemJudgeCase;
import com.sakura.oj.service.ProblemJudgeCaseService;
import org.springframework.stereotype.Service;

/**
 * 题目用例服务类
 */
@Service
public class ProblemJudgeCaseServiceImpl extends ServiceImpl<ProblemJudgeCaseMapper, ProblemJudgeCase> implements ProblemJudgeCaseService {
}
