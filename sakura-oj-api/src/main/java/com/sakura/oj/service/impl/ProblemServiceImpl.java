package com.sakura.oj.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sakura.oj.common.ErrorCode;
import com.sakura.oj.exception.ThrowUtils;
import com.sakura.oj.mapper.ProblemMapper;
import com.sakura.oj.model.dto.problem.ProblemQueryRequest;
import com.sakura.oj.model.entity.JudgeConfig;
import com.sakura.oj.model.entity.Problem;
import com.sakura.oj.model.vo.ProblemVO;
import com.sakura.oj.service.ProblemService;
import com.sakura.oj.service.ProblemTagService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 题目服务实现
 */
@Service
@Slf4j
public class ProblemServiceImpl extends ServiceImpl<ProblemMapper, Problem> implements ProblemService {

    @Resource
    private ProblemTagService problemTagService;

    /**
     * 校验数据
     *
     * @param problem
     * @param add     对创建的数据进行校验
     */
    @Override
    public void validProblem(Problem problem, boolean add) {
        ThrowUtils.throwIf(problem == null, ErrorCode.PARAMS_ERROR);

        String title = problem.getTitle();
        // 创建数据时，参数不能为空
        if (add) {

            ThrowUtils.throwIf(StringUtils.isBlank(title), ErrorCode.PARAMS_ERROR);
        }
        // 修改数据时，有参数则校验

        if (StringUtils.isNotBlank(title)) {
            ThrowUtils.throwIf(title.length() > 80, ErrorCode.PARAMS_ERROR, "标题过长");
        }
    }

    /**
     * 获取查询条件
     *
     * @param problemQueryRequest
     * @return
     */
    @Override
    public QueryWrapper<Problem> getQueryWrapper(ProblemQueryRequest problemQueryRequest) {
        QueryWrapper<Problem> queryWrapper = new QueryWrapper<>();
        if (problemQueryRequest == null) {
            return queryWrapper;
        }
        Long id = problemQueryRequest.getId();
        String title = problemQueryRequest.getTitle();
        String content = problemQueryRequest.getContent();
        String searchText = problemQueryRequest.getSearchText();

        // 从多字段中搜索
        if (StringUtils.isNotBlank(searchText)) {
            // 需要拼接查询条件
            queryWrapper.and(qw -> qw.like("title", searchText).or().like("content", searchText));
        }
        // 模糊查询
        queryWrapper.like(StringUtils.isNotBlank(title), "title", title);
        queryWrapper.like(StringUtils.isNotBlank(content), "content", content);

        // 精确查询
        queryWrapper.eq(ObjectUtils.isNotEmpty(id), "id", id);

        return queryWrapper;
    }

    /**
     * 获取题目封装
     *
     * @param problem
     * @return
     */
    @Override
    public ProblemVO getProblemVO(Problem problem) {
        // 对象转封装类
        ProblemVO problemVO = ProblemVO.objToVo(problem);

        List<String> tags = problemTagService.listByProblemId(problemVO.getId());
        problemVO.setTags(tags);

        String judgeConfig = problem.getJudgeConfig();
        problemVO.setJudgeConfig(JSONUtil.toBean(judgeConfig, JudgeConfig.class));

        return problemVO;
    }

    /**
     * 分页获取题目封装
     *
     * @return
     */
    @Override
    public Page<ProblemVO> getProblemVOPage(Page<Problem> problemPage, HttpServletRequest request) {
        List<Problem> problemList = problemPage.getRecords();
        Page<ProblemVO> problemVOPage = new Page<>(problemPage.getCurrent(), problemPage.getSize(), problemPage.getTotal());
        if (CollUtil.isEmpty(problemList)) {
            return problemVOPage;
        }
        // 对象列表 => 封装对象列表
        List<ProblemVO> problemVOList = problemList.stream().map(ProblemVO::objToVo).collect(Collectors.toList());
        problemVOPage.setRecords(problemVOList);
        return problemVOPage;
    }


    /**
     * 综合条件分页查询题目
     *
     * @param page                分页参数
     * @param problemQueryRequest 查询条件
     * @return 分页题目列表
     */
    @Override
    public Page<Problem> searchProblemPage(Page<Problem> page, ProblemQueryRequest problemQueryRequest) {
        if (problemQueryRequest == null) {
            return this.page(page);
        }

        // 调用Mapper的方法，直接在数据库层面进行所有条件的查询和分页
        return baseMapper.selectPageWithAll(page, problemQueryRequest);
    }
}
