package com.sakura.oj.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sakura.oj.mapper.ProblemTagMapper;
import com.sakura.oj.model.entity.ProblemTag;
import com.sakura.oj.service.ProblemTagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ProblemTagServiceImpl extends ServiceImpl<ProblemTagMapper, ProblemTag> implements ProblemTagService {
}
