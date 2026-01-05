package com.b2.boot.app.Infrastructure.annotations;

import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface BoardTable {

    // 自定义表名
    String value() default "";
}
