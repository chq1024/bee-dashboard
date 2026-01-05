package com.b2.boot.app.Infrastructure.enums;

import lombok.Getter;

@Getter
public enum MissionStatusEnum {
    CREATED(0),
    RUNNING(1),
    STOP(2),
    FINISHED(3),
    END(4),
    QUIT(6),
    DELETED(-1),
    ;
    private final Integer code;
    MissionStatusEnum(Integer code) {
        this.code = code;
    }
}
