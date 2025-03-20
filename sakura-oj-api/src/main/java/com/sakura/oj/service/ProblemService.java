package com.sakura.oj.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sakura.oj.model.dto.problem.ProblemQueryRequest;
import com.sakura.oj.model.entity.Problem;
import com.sakura.oj.model.vo.ProblemVO;

import javax.servlet.http.HttpServletRequest;

/**
 * 题目服务
 */
public interface ProblemService extends IService<Problem> {

    /**
     * 校验数据
     *
     * @param problem
     * @param add     对创建的数据进行校验
     */
    void validProblem(Problem problem, boolean add);

    /**
     * 获取查询条件
     *
     * @param problemQueryRequest
     * @return
     */
    QueryWrapper<Problem> getQueryWrapper(ProblemQueryRequest problemQueryRequest);

    /**
     * 获取题目封装
     *
     * @param problem
     * @param request
     * @return
     */
    ProblemVO getProblemVO(Problem problem, HttpServletRequest request);

    /**
     * 分页获取题目封装
     *
     * @param problemPage
     * @param request
     * @return
     */
    Page<ProblemVO> getProblemVOPage(Page<Problem> problemPage, HttpServletRequest request);


    /**
     * 综合条件分页查询题目
     *
     * @param page                分页参数
     * @param problemQueryRequest 查询条件
     * @return 分页题目列表
     */
    Page<Problem> searchProblemPage(Page<Problem> page, ProblemQueryRequest problemQueryRequest);

}
