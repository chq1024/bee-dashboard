package com.b2.boot.app.domain.missions.mapper;

import com.b2.boot.core.common.B2Mapper;
import com.b2.boot.app.domain.missions.po.Mission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MissionMapper extends B2Mapper<Mission> {

    @Select("${sql}")
    List<Mission> missions(String sql);
}
