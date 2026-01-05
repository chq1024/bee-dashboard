package com.b2.boot.app.Infrastructure.mapper;

import com.b2.boot.app.Infrastructure.dto.BoardDTO;
import com.b2.boot.app.Infrastructure.form.DashboardRequest;
import com.b2.boot.app.Infrastructure.utils.AdvancedFilterUtil;
import com.b2.boot.app.domain.boards.po.Board;
import com.bee.core.domain.B2ConvertMapper;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

@Mapper(uses = AdvancedFilterUtil.class)
public interface BoardConvertMapper extends B2ConvertMapper {

    BoardConvertMapper INSTANCE = Mappers.getMapper(BoardConvertMapper.class);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "name",target = "name")
    @Mapping(source = "groups",target = "groups")
    @Mapping(source = "fields",target = "fields",qualifiedByName = "field2String")
    @Mapping(source = "express",target = "express",qualifiedByName = "express2String")
    @Mapping(source = "orderBy",target = "orderBy",qualifiedByName = "orderBy2String")
    Board copy2Domain(BoardDTO boardDTO, @MappingTarget Board board);

    @Mapping(source = "fields",target = "fields",qualifiedByName = "string2Field")
    @Mapping(source = "express",target = "express",qualifiedByName = "string2Express")
    @Mapping(source = "orderBy",target = "orderBy",qualifiedByName = "string2OrderBy")
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_DEFAULT)
    BoardDTO toDto(Board mission);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    BoardDTO req2Dto(DashboardRequest request);
}
