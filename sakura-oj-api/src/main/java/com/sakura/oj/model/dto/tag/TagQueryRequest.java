package com.sakura.oj.model.dto.tag;

import com.sakura.oj.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 查询标签请求
 *
 * @author Sakura
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TagQueryRequest extends PageRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * id
     */
    private Long id;
    /**
     * 标签名称
     */
    private String name;

    /**
     * 标签分类（0: 基本; 1: 算法; 2：基本数据结构；3：高级数据结构；4：技巧；5: 数学；6:其他；7：语言）
     */
    private List<Integer> categoryList;
}