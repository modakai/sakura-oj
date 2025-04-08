package com.sakura.oj.model.enums;

import lombok.Getter;

/**
 * 题目是否发布状态
 */
@Getter
public enum ProblemStatusEnum {

    // 状态（0，未发布。1 发布）
    UNPUBLISHED(0, "未发布"),
    PUBLISHED(1, "发布");

    final Integer value;
    final String text;

    ProblemStatusEnum(Integer value, String text) {
        this.value = value;
        this.text = text;
    }


}
