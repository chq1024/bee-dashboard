package com.b2.boot.app.Infrastructure.form;

import com.bee.core.annotations.B2CreateGroup;
import com.bee.core.annotations.B2UpdateGroup;
import com.bee.core.annotations.IsFuture;
import com.b2.boot.app.Infrastructure.enums.MissionGradeEnum;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
public class MissionRequest {

    @NotEmpty(groups = {B2CreateGroup.class,B2UpdateGroup.class},message = "任务名称必填")
    private String name;
    private String links;
    private String remarks;
    @IsFuture(message = "截止时间不能小于当前时间")
    private Long ddlTime;
    @JsonSetter(nulls = Nulls.SKIP)
    private Integer grade = MissionGradeEnum.NORMAL.getCode();
    private String tags;
    @JsonSetter(nulls = Nulls.SKIP)
    private Boolean follower = Boolean.FALSE;
    @JsonSetter(nulls = Nulls.SKIP)
    private List<Long> receives = new ArrayList<>();
    @NotNull(groups = B2UpdateGroup.class,message = "版本号不能为空")
    private Long version;
}
