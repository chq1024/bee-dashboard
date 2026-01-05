package com.b2.boot.app.domain.missions.po;

import com.b2.boot.app.Infrastructure.enums.MissionGradeEnum;
import com.b2.boot.app.Infrastructure.enums.MissionStatusEnum;
import com.b2.boot.app.Infrastructure.utils.UniqueIdUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.bee.core.domain.DomainTimeVersion;
import com.bee.core.domain.MapperSupport;
import com.bee.core.utils.SessionUtil;
import com.b2.boot.app.domain.missions.mapper.MissionMapper;
import com.b2.boot.app.Infrastructure.annotations.BoardField;
import com.b2.boot.app.Infrastructure.annotations.BoardTable;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.List;
import java.util.function.Supplier;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "mission",autoResultMap = true)
@BoardTable
public class Mission extends DomainTimeVersion implements MapperSupport<Mission,MissionMapper> {

    @Getter(lazy = true)
    private final static MissionMapper mapper = MapperSupport.getBean(MissionMapper.class);

    @TableId(type = IdType.AUTO)
    private Long id;
    @BoardField(name = "任务编号",query = true)
    private String mid;
    @BoardField(name = "任务名称")
    private String name;
    @BoardField(name = "任务链接")
    private String links;
    @BoardField(name = "备注说明")
    private String remarks;
    @BoardField(name = "状态",query = true)
    private Integer status;
    @BoardField(name = "开始时间")
    private Long beginTime;
    @BoardField(name = "结束时间")
    private Long endTime;
    @BoardField(name = "期待完成时间",query = true)
    private Long ddlTime;
    @BoardField(name = "上次催办时间")
    private Long expeditingTime; // 催办时间
    @BoardField(name = "紧急程度",query = true)
    private Integer grade;
    @BoardField(name = "标签",query = true)
    private String tags;
    @BoardField(name = "创建者",query = true)
    private Long creator;
    @BoardField(name = "执行者",query = true)
    private String receives;
    @BoardField(name = "运行中")
    private String runners;
    @BoardField(name = "已完成")
    private String finishers;

    public static Mission init() {
        Mission mission = new Mission();
        mission.setMid(UniqueIdUtil.mid());
        mission.setStatus(MissionStatusEnum.CREATED.getCode());
        mission.setCreator(SessionUtil.uid());
        mission.setGrade(MissionGradeEnum.NORMAL.getCode());
        return mission;
    }

    public static Mission one(String mid, Supplier<? extends RuntimeException> supplier) {
        LambdaQueryWrapper<Mission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Mission::getMid,mid);
        Mission mission = getMapper().selectOne(queryWrapper);
        if (mission == null) {
            throw supplier.get();
        }
        return mission;
    }

    public static void update(Mission mission,Supplier<? extends RuntimeException> supplier) {
        int updated = getMapper().updateById(mission);
        if (updated == 0) {
            throw supplier.get();
        }
    }

//    public static List<Mission> exec(String sql, long offset, long size) {
//        sql += " LIMIT " + offset + "," + size;
//        return getMapper().missions(sql);
//    }

    public static List<Mission> exec(QueryWrapper<Mission> queryWrapper, long offset, long size) {
        PageDTO<Mission> page = new PageDTO<>(offset,size);
        PageDTO<Mission> missionPageList = getMapper().selectPage(page, queryWrapper);
        List<Mission> missions = missionPageList.getRecords();
        return missions;
    }

    public Mission create() {
        getMapper().insert(this);
        return this;
    }
}
