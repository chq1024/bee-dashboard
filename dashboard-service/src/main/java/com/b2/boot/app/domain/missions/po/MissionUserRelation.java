package com.b2.boot.app.domain.missions.po;

import com.b2.boot.app.Infrastructure.enums.MissionRoleEnum;
import com.b2.boot.app.domain.missions.mapper.MissionUserRelationMapper;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bee.core.domain.MapperSupport;
import com.bee.core.utils.BitUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data
@AllArgsConstructor
@Builder
public class MissionUserRelation implements MapperSupport<MissionUserRelation, MissionUserRelationMapper> {

    @Getter(lazy = true)
    private final static MissionUserRelationMapper mapper = MapperSupport.getBean(MissionUserRelationMapper.class);

    @TableId(type = IdType.AUTO)
    private Long id;
    private String mid;
    private Long uid;
    private Integer score;

    private static MissionUserRelation init(Long uid, String mid) {
        return MissionUserRelation.builder().uid(uid).mid(mid).build();
    }

    public static void batchCreate(String mid, Map<Long, List<MissionRoleEnum>> roles) {
        MissionUserRelationMapper userRelationMapper = getMapper();
        List<MissionUserRelation> missionUserRelations = roles.entrySet().stream().map(entry -> {
            Long uid = entry.getKey();
            List<MissionRoleEnum> roleEnums = entry.getValue();
            MissionUserRelation missionUserRelation = init(uid, mid);
            Integer[] roleArray = roleEnums.stream().map(Enum::ordinal).toArray(Integer[]::new);
            missionUserRelation.setScore(BitUtil.calc(roleArray));
            return missionUserRelation;
        }).collect(Collectors.toList());
        userRelationMapper.insert(missionUserRelations);
    }

    public static void create(Long uid, String mid, List<MissionRoleEnum> roles) {
        MissionUserRelation missionUserRelation = init(uid, mid);
        Integer[] ordinals = roles.stream().map(Enum::ordinal).toArray(Integer[]::new);
        missionUserRelation.setScore(BitUtil.calc(ordinals));
        getMapper().insert(missionUserRelation);
    }

    public static List<MissionUserRelation> queryByMid(String mid) {
        LambdaQueryWrapper<MissionUserRelation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MissionUserRelation::getMid,mid);
        return getMapper().selectList(queryWrapper);
    }

    public static MissionUserRelation queryByUidAndMid(Long uid,String mid) {
        LambdaQueryWrapper<MissionUserRelation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MissionUserRelation::getUid,uid).eq(MissionUserRelation::getMid,mid);
        return getMapper().selectOne(queryWrapper);
    }

    public static void deleteById(Long id) {
        getMapper().deleteById(id);
    }

    public static void update(MissionUserRelation missionUserRelation) {
        getMapper().updateById(missionUserRelation);
    }
}
