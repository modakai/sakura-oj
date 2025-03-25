package com.sakura.oj.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sakura.oj.common.ErrorCode;
import com.sakura.oj.exception.BusinessException;
import com.sakura.oj.mapper.ProblemSubmitMapper;
import com.sakura.oj.model.dto.problem.JudgeInfo;
import com.sakura.oj.model.dto.problem.ProblemSubmitRequest;
import com.sakura.oj.model.dto.submit.SubmitQueryRequest;
import com.sakura.oj.model.entity.Problem;
import com.sakura.oj.model.entity.ProblemSubmit;
import com.sakura.oj.model.enums.ProblemSubmitLanguageEnum;
import com.sakura.oj.model.enums.ProblemSubmitStatusEnum;
import com.sakura.oj.model.vo.SubmitVo;
import com.sakura.oj.service.ProblemService;
import com.sakura.oj.service.ProblemSubmitService;
import com.sakura.oj.utils.UserHolder;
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
        JudgeInfo judgeInfo = new JudgeInfo();
        problemSubmit.setJudgeInfo(JSONUtil.toJsonStr(judgeInfo));
        problemSubmit.setStatus(ProblemSubmitStatusEnum.WAITING.getValue());

        boolean save = this.save(problemSubmit);
        if (!save) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "题目提交失败");
        }
        return problemSubmit.getId();
    }

    @Override
    public Page<SubmitVo> searchSubmitPageVo(Page<ProblemSubmit> page, SubmitQueryRequest submitQueryRequest) {
        // 1. 构建查询条件
        Long problemId = submitQueryRequest.getProblemId();
        Long userId = UserHolder.getUserId();

        Problem problem = problemService.getById(problemId);
        if (ObjectUtils.isEmpty(problem)) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "题目不存在");
        }

        LambdaQueryWrapper<ProblemSubmit> queryWrapper = getQueryWrapper(submitQueryRequest);
        queryWrapper.eq(ObjectUtils.isNotEmpty(userId), ProblemSubmit::getUserId, userId);

        // 2. 查询数据
        this.page(page, queryWrapper);

        // 3. 封装返回
        return new Page<>() {{
            setTotal(page.getTotal());
            setPages(page.getPages());
            setCurrent(page.getCurrent());
            setSize(page.getSize());
            setRecords(page.getRecords().stream().map(problemSubmit -> {
                SubmitVo submitVo = new SubmitVo();
                submitVo.setId(problemSubmit.getId());
                submitVo.setProblemId(problemSubmit.getProblemId());
                submitVo.setCode(problemSubmit.getCode());
                submitVo.setLanguage(problemSubmit.getLanguage());
                submitVo.setStatus(problemSubmit.getStatus());
                String judgeInfo = problemSubmit.getJudgeInfo();
                submitVo.setJudgeInfo(JSONUtil.toBean(judgeInfo, JudgeInfo.class, true));
                return submitVo;
            }).toList());
        }};
    }

    @Override
    public LambdaQueryWrapper<ProblemSubmit> getQueryWrapper(SubmitQueryRequest submitQueryRequest) {
        Long id = submitQueryRequest.getId();
        Long problemId = submitQueryRequest.getProblemId();
        String language = submitQueryRequest.getLanguage();
        Integer status = submitQueryRequest.getStatus();


        LambdaQueryWrapper<ProblemSubmit> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ObjectUtils.isNotEmpty(id), ProblemSubmit::getId, id);
        queryWrapper.eq(ObjectUtils.isNotEmpty(problemId), ProblemSubmit::getProblemId, problemId);
        queryWrapper.eq(ObjectUtils.isNotEmpty(language), ProblemSubmit::getLanguage, language);
        queryWrapper.eq(ObjectUtils.isNotEmpty(status), ProblemSubmit::getStatus, status);
        return queryWrapper;
    }

}




