package com.sakura.oj.model.vo;

import com.sakura.oj.judge.codesandbox.model.JudgeInfo;
import lombok.Data;

import java.io.Serializable;

/**
 * 提交信息
 */
@Data
public class SubmitVo implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 题目 id
     */
    private Long problemId;

    /**
     * 代码的语言
     */
    private String language;

    /**
     * 提交的代码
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

}
