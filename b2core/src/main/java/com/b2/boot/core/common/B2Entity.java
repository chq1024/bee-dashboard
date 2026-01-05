package com.b2.boot.core.common;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
@SuperBuilder
public class B2Entity implements Serializable {

    @Serial
    private static final long serialVersionUID = -227136438016210652L;

    private Long createTime;
    private Long updateTime;
}
