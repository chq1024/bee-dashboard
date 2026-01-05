package com.b2.boot.app.Infrastructure.enums;

import lombok.Getter;

@Getter
public enum MissionGradeEnum {

    LOWER(-1),
    NORMAL(0),
    URGENT(1),
    GRAVE(2),
    ;
    private final Integer code;
    MissionGradeEnum(Integer code) {
        this.code = code;
    }
}
