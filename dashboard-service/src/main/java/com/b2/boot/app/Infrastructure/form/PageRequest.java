package com.b2.boot.app.Infrastructure.form;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class PageRequest {
    @NotNull(message = "页码不能为空")
    @Min(value = 1L,message = "请输入正确页码")
    private Long page;
    @NotNull(message = "页数量不能为空")
//    @IsIn(value = {10L,20L,50L},message = "请输入正确页数量")
    private Long size;
}
