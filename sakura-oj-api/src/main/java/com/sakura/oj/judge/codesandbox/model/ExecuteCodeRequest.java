package com.sakura.oj.judge.codesandbox.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 执行代码请求
 *
 * @author Sakura
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ExecuteCodeRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private String code;
    private List<String> inputList;
    private String language;
    private String url;
}
