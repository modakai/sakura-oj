package com.sakura.oj.model.vo;

import com.sakura.oj.judge.codesandbox.model.JudgeInfo;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 题目提交Vo
 */
@Data
public class ProblemSubmitVo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * id
     */
    private Long id;
    /**
     * 题目 id
     */
    private Long problemId;
    /**
     * 提交用户
     */
    private Long userId;
    /**
     * 代码的语言
     */
    private String language;
    /**
     * 用户代码
     */
    private String code;
    /**
     * 判题信息（json 对象）
     */
    private JudgeInfo judgeInfo;
    /**
     * 判题状态；0-待判题，1 判题中, 2-通过，3-失败
     */
    private Integer status;
    /**
     * 提交记录的用户信息
     */
    private UserVO userVO;
    /**
     * 提交时间
     */
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}