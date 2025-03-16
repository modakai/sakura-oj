package com.sakura.oj.model.dto.tag;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 更新标签请求
 *
 * @author <a href="https://github.com/liyupi">程序员鱼皮</a>
 * @from <a href="https://www.code-nav.cn">编程导航学习圈</a>
 */
@Data
public class TagUpdateRequest implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * id
     */
    @NotNull(message = "id必须传递")
    private Long id;
    /**
     * 标签名称
     */
    @NotBlank(message = "标签名称不能为空")
    private String name;
    /**
     * 标签分类（0: 基本; 1: 算法; 2：基本数据结构；3：高级数据结构；4：技巧；5: 数学；6:其他；7：语言）
     */
    @NotNull(message = "标签分类不能为空")
    @Min(value = 0, message = "标签分类不合法")
    @Max(value = 7, message = "标签分类不合法")
    private Integer category;
}