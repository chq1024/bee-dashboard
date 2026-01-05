package com.b2.boot.app.Infrastructure.form;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Getter
@Setter
public class MissionHandleRequest {
    @NotEmpty(message = "参数不能为空")
    private String name;
    @NotNull(message = "版本号不能为空")
    private Long version;
}
