package com.sakura.oj.model.enums;

import lombok.Getter;

/**
 * 题目难易度枚举
 *
 * @author Sakura
 */
@Getter
public enum DifficultyEnum {

    EASY("EASY", "简单"),
    MEDIUM("MEDIUM", "中等"),
    HARD("HARD", "困难");

    final String value;
    final String text;

    DifficultyEnum(String value, String text) {
        this.value = value;
        this.text = text;
    }

}
