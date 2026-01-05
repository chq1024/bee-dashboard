package com.b2.boot.app.Infrastructure.annotations;

import java.lang.annotation.*;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface BoardField {

    // 自定义字段名 用于筛选字段
    String value() default "";
    // 自定义显示名 用于board展示列名称
    String name() default "";
    // 是否是筛选字段
    boolean query() default false;
}
