package com.sakura.oj.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sakura.oj.common.ErrorCode;
import com.sakura.oj.exception.BusinessException;
import com.sakura.oj.mapper.ProblemSubmitMapper;
import com.sakura.oj.model.dto.problem.ProblemSubmitRequest;
import com.sakura.oj.model.entity.Problem;
import com.sakura.oj.model.entity.ProblemSubmit;
import com.sakura.oj.model.enums.ProblemSubmitLanguageEnum;
import com.sakura.oj.model.enums.ProblemSubmitStatusEnum;
import com.sakura.oj.service.ProblemService;
import com.sakura.oj.service.ProblemSubmitService;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * @author Sakura
 * @description 针对表【problem_submit(题目提交表)】的数据库操作Service实现
 * @createDate 2025-03-19 20:27:42
 */
@Service
public class ProblemSubmitServiceImpl extends ServiceImpl<ProblemSubmitMapper, ProblemSubmit>
        implements ProblemSubmitService {

    @Resource
    private ProblemService problemService;

    // todo 后期使用redis做幂等，多次提交拦截，让数据库只生成一条记录，避免重复提交
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long doProblemSubmit(Long userId, ProblemSubmitRequest form) {

        // 判断传入的语言是否合法
        String language = form.getLanguage();
        ProblemSubmitLanguageEnum languageEnum = ProblemSubmitLanguageEnum.getEnumByValue(language);
        if (languageEnum == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "不支持的编程语言");
        }

        // 1. 查询题目是否存在
        Long problemId = form.getProblemId();
        Problem problem = problemService.getById(problemId);
        if (ObjectUtils.isEmpty(problem)) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "题目不存在");
        }

        ProblemSubmit problemSubmit = new ProblemSubmit();
        problemSubmit.setProblemId(problemId);
        problemSubmit.setUserId(userId);
        problemSubmit.setLanguage(language);
        problemSubmit.setCode(form.getCode());

        problemSubmit.setJudgeInfo("{}");
        problemSubmit.setStatus(ProblemSubmitStatusEnum.WAITING.getValue());

        boolean save = this.save(problemSubmit);
        if (!save) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "题目提交失败");
        }
        return problemSubmit.getId();
    }
}




