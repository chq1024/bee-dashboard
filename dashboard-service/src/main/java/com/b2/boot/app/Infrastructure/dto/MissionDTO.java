package com.b2.boot.app.Infrastructure.dto;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class MissionDTO extends DTOTimeVersion {
    private Long id;
    private String mid;
    private String name;
    private String links;
    private String remarks;
    private Integer status;
    private Long beginTime;
    private Long endTime;
    private Long ddlTime;
    private Long expeditingTime; // 催办时间
    private Integer grade;
    private String tags;
    private Long creator;

    // ADD+
    private Boolean follower;
    private List<Long> receives;
    private List<Long> runners;
    private List<Long> finishers;
}
