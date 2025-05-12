package com.sakura.oj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sakura.oj.model.entity.ProblemSubmit;
import com.sakura.oj.model.vo.DailySubmissionStat;
import com.sakura.oj.model.vo.UserRankVo;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * @author Sakura
 * @description 针对表【problem_submit(题目提交表)】的数据库操作Mapper
 * @createDate 2025-03-19 20:27:42
 * @Entity generator.domain.ProblemSubmit
 */
public interface ProblemSubmitMapper extends BaseMapper<ProblemSubmit> {

    List<DailySubmissionStat> selectSubmissionStats(@Param("userId") Long userId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    List<UserRankVo> selectSubmissionScore(@Param("pageSize") Long pageSize);
}




