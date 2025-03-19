package com.sakura.oj.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sakura.oj.model.entity.ProblemTag;

import java.util.List;

/**
 * 题目标签服务
 */
public interface ProblemTagService extends IService<ProblemTag> {

    /**
     * 根据标签ID列表获取题目ID列表
     *
     * @param tagIdList 标签ID列表
     * @return 题目ID列表
     */
    List<Long> getProblemIdListByTagIds(List<Integer> tagIdList);

}
