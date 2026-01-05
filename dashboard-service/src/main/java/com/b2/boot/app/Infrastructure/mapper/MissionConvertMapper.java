package com.b2.boot.app.Infrastructure.mapper;


import com.b2.boot.app.Infrastructure.dto.MissionDTO;
import com.b2.boot.app.Infrastructure.form.MissionRequest;
import com.b2.boot.app.domain.missions.po.Mission;
import com.bee.core.domain.B2ConvertMapper;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;


@Mapper
public interface MissionConvertMapper extends B2ConvertMapper {
    MissionConvertMapper INSTANCE = Mappers.getMapper(MissionConvertMapper.class);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "name",target = "name")
    @Mapping(source = "remarks",target = "remarks")
    @Mapping(source = "ddlTime",target = "ddlTime")
    @Mapping(source = "grade",target = "grade")
    @Mapping(source = "tags",target = "tags")
    @Mapping(source = "receives", target = "receives", qualifiedByName = "list2String")
    Mission copy2Domain(MissionDTO missionDTO, @MappingTarget Mission mission);

    @Mapping(source = "receives",target = "receives", qualifiedByName = "string2List")
    @Mapping(source = "runners",target = "runners", qualifiedByName = "string2List")
    @Mapping(source = "finishers",target = "finishers", qualifiedByName = "string2List")
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_DEFAULT)
    MissionDTO toDto(Mission mission);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    MissionDTO req2Dto(MissionRequest request);
}
