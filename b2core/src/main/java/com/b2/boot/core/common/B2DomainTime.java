package com.b2.boot.core.common;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor(force = true)
@SuperBuilder
public class B2DomainTime {
    private Long createTime;
    private Long updateTime;
}
