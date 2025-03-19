package com.sakura.oj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sakura.oj.mapper.ProblemTagMapper;
import com.sakura.oj.model.entity.ProblemTag;
import com.sakura.oj.service.ProblemTagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ProblemTagServiceImpl extends ServiceImpl<ProblemTagMapper, ProblemTag> implements ProblemTagService {
    
    /**
     * 根据标签ID列表获取题目ID列表
     *
     * @param tagIdList 标签ID列表
     * @return 题目ID列表
     */
    @Override
    public List<Long> getProblemIdListByTagIds(List<Integer> tagIdList) {
        if (tagIdList == null || tagIdList.isEmpty()) {
            return null;
        }
        
        // 查询所有符合条件的题目标签关联
        QueryWrapper<ProblemTag> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("tag_id", tagIdList);
        List<ProblemTag> problemTagList = this.list(queryWrapper);
        
        // 提取题目ID并去重
        return problemTagList.stream()
                .map(ProblemTag::getProblemId)
                .distinct()
                .collect(Collectors.toList());
    }
}
