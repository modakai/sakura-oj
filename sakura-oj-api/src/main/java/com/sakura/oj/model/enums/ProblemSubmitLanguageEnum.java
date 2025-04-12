package com.sakura.oj.model.enums;

import lombok.Getter;

/**
 * 题目提交语言枚举
 *
 * @author Sakura
 */
@Getter
public enum ProblemSubmitLanguageEnum {

    JAVA("Java", "java"),
    GOLANG("Golang", "go"),
    CPP("C++", "cpp"),
    PYTHON3("Python3", "python");

    final String value;
    final String text;

    ProblemSubmitLanguageEnum(String value, String text) {
        this.value = value;
        this.text = text;
    }

    public static ProblemSubmitLanguageEnum getEnumByValue(String value) {
        if (value == null) {
            return null;
        }
        for (ProblemSubmitLanguageEnum problemSubmitLanguageEnum : ProblemSubmitLanguageEnum.values()) {
            if (problemSubmitLanguageEnum.value.equals(value)) {
                return problemSubmitLanguageEnum;
            }
        }
        return null;
    }

}
