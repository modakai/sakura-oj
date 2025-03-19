package com.sakura.oj.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sakura.oj.model.dto.tag.TagQueryRequest;
import com.sakura.oj.model.entity.Tag;

/**
 * 标签服务
 */
public interface TagService extends IService<Tag> {


    /**
     * 获取查询条件
     *
     * @param tagQueryRequest
     * @return
     */
    QueryWrapper<Tag> getQueryWrapper(TagQueryRequest tagQueryRequest);
}
