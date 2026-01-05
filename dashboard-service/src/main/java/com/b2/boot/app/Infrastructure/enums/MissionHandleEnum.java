package com.b2.boot.app.Infrastructure.enums;

import java.util.Arrays;
import java.util.function.Supplier;

public enum MissionHandleEnum {
    CREATE,
    START,
    END,
    STOP,
    RESTART,
    FINISH,
    QUIT,
    DELETE,
    ;
    MissionHandleEnum() {}

    public static MissionHandleEnum valueByName(String name, Supplier<? extends RuntimeException> supplier) {
        return Arrays.stream(values()).filter(r->r.name().equalsIgnoreCase(name)).findAny().orElseThrow(supplier);
    }
}
