package com.b2.boot.app.Infrastructure.utils;

import java.util.UUID;

public class UniqueIdUtil {

    public static String mid() {
        return UUID.randomUUID().toString().replace("-","");
    }

    public static String bid() {
        return UUID.randomUUID().toString().replace("-","");
    }
}
