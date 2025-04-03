package com.sakura.oj.model.dto.problem;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 更新题目请求
 * todo 接受判题用例、标签等更新信息。以便修改数据
 *
 * @author sakura
 */
@Data
public class ProblemUpdateRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @NotNull(message = "题目id必须传递")
    private Long id;

    /**
     * 内容
     */
    @NotBlank(message = "题目内容不能为空")
    private String content;

    /**
     * 难度；EASY简单，MEDIUM中等，HARD困难
     */
    private String difficulty;

    /**
     * 判题配置（json 对象）
     */
    @NotBlank(message = "判题配置不能为空")
    private String judgeConfig;

    /**
     * 状态（0，未发布。1 发布）
     */
    @Max(value = 1, message = "状态值不合法")
    @Min(value = 0, message = "状态值不合法")
    private Integer status;
}