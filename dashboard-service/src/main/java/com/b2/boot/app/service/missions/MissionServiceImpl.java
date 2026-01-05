package com.b2.boot.app.service.missions;

import com.b2.boot.app.Infrastructure.dto.BoardDTO;
import com.b2.boot.app.Infrastructure.dto.BoardResponse;
import com.b2.boot.app.Infrastructure.dto.MissionDTO;
import com.b2.boot.app.Infrastructure.enums.MissionRoleEnum;
import com.b2.boot.app.Infrastructure.enums.MissionStatusEnum;
import com.b2.boot.app.Infrastructure.utils.AdvancedFilterUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bee.core.domain.B2Exception;
import com.bee.core.utils.BitUtil;
import com.bee.core.utils.MapperUtil;
import com.bee.core.utils.SessionUtil;
import com.b2.boot.app.domain.missions.service.IMissionService;
import com.b2.boot.app.domain.boards.po.Board;
import com.b2.boot.app.domain.missions.po.Mission;
import com.b2.boot.app.domain.missions.po.MissionUserRelation;
import com.b2.boot.app.Infrastructure.mapper.BoardConvertMapper;
import com.b2.boot.app.Infrastructure.mapper.MissionConvertMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MissionServiceImpl implements IMissionService {

    @Override
    @Transactional
    public MissionDTO create(MissionDTO missionDTO) {
        Mission mission = MissionConvertMapper.INSTANCE.copy2Domain(missionDTO, Mission.init());
        mission = mission.create();

        Long uid = SessionUtil.uid();
        List<Long> receives = missionDTO.getReceives();
        Map<Long, List<MissionRoleEnum>> uidRoleMap = new HashMap<>(receives.size() + 1);
        uidRoleMap.put(uid, missionRole(uid, uid, missionDTO.getFollower(), missionDTO.getReceives()));
        receives.forEach(receive -> uidRoleMap.put(receive, List.of(MissionRoleEnum.PARTNER)));
        MissionUserRelation.batchCreate(mission.getMid(), uidRoleMap);
        return MissionConvertMapper.INSTANCE.toDto(mission);
    }

    @Override
    @Transactional
    public MissionDTO editor(String mid, MissionDTO missionDTO) {
        Mission mission = Mission.one(mid, () -> {
            throw new B2Exception("未查询到匹配数据");
        });
        versionCheck(missionDTO.getVersion(), mission.getVersion());
        Integer status = mission.getStatus();
        if (!(MissionStatusEnum.CREATED.getCode().equals(status) || MissionStatusEnum.STOP.getCode().equals(status) || MissionStatusEnum.QUIT.getCode().equals(status))) {
            throw new B2Exception("操作异常，当前状态不支持修改");
        }
        if (!mission.getCreator().equals(SessionUtil.uid())) {
            throw new B2Exception("您无法执行该操作，请联系创建者");
        }

        MissionUserRelation relation = MissionUserRelation.queryByUidAndMid(SessionUtil.uid(), mid);
        Integer calc = BitUtil.calc(new Integer[]{MissionRoleEnum.FOLLOWERS.ordinal()});
        boolean isFollower = (relation.getScore() & calc) == calc ;
        if (!missionDTO.getFollower().equals(isFollower)) {
            Boolean follower = missionDTO.getFollower();
            int score = Boolean.TRUE.equals(follower) ? calc : -calc;
            relation.setScore(relation.getScore() + score);
            MissionUserRelation.update(relation);
        }

        String beforeReceivers = mission.getReceives();
        mission = MissionConvertMapper.INSTANCE.copy2Domain(missionDTO, mission);

        HashSet<Long> beforeReceives = new HashSet<>(MapperUtil.string2List(beforeReceivers, Long.class));
        HashSet<Long> currReceives = new HashSet<>(MapperUtil.string2List(mission.getReceives(), Long.class));
        if (!currReceives.equals(beforeReceives)) {
            List<MissionUserRelation> missionUserRelations = MissionUserRelation.queryByMid(mission.getMid());
            for (MissionUserRelation missionUserRelation : missionUserRelations) {
                int beforeScore = missionUserRelation.getScore();
                int updateScore = BitUtil.calc(new Integer[]{MissionRoleEnum.PARTNER.ordinal()});
                boolean beforeIsReceive = (beforeScore & updateScore) == updateScore;
                if ((!beforeIsReceive && !currReceives.contains(missionUserRelation.getUid())) ||
                        beforeIsReceive && currReceives.contains(missionUserRelation.getUid())) {
                    currReceives.remove(missionUserRelation.getUid());
                    continue;
                }
                if (beforeIsReceive && !currReceives.contains(missionUserRelation.getUid())) {
                    if (beforeScore - updateScore == 0) {
                        MissionUserRelation.deleteById(missionUserRelation.getId());
                        continue;
                    }
                    updateScore = -updateScore;
                }
                missionUserRelation.setScore(beforeScore + updateScore);
                MissionUserRelation.update(missionUserRelation);
                currReceives.remove(missionUserRelation.getUid());
            }

            Map<Long, List<MissionRoleEnum>> roleMap = currReceives.stream().collect(Collectors.toMap(k -> k, v -> List.of(MissionRoleEnum.PARTNER)));
            MissionUserRelation.batchCreate(mid, roleMap);
        }
        // 每次更新清除已确认数据
        mission.setRunners(null);
        mission.setFinishers(null);

        Mission.update(mission, () -> new B2Exception("操作失败，请刷新后重试"));
        return MissionConvertMapper.INSTANCE.toDto(mission);
    }


    @Override
    public BoardResponse<MissionDTO> overview(String bid, Long page, Long size) {
        Board board = Board.one(bid, () -> new B2Exception("未查询到匹配数据"));
        BoardDTO boardDTO = BoardConvertMapper.INSTANCE.toDto(board);
//        String sql = AdvancedFilterUtil.parse2Sql(boardDTO.getTab(),boardDTO.getExpress(), boardDTO.getGroups(), boardDTO.getOrderBy());
//        List<Mission> missions = Mission.exec(sql,(page - 1) * size,size);
        QueryWrapper<Mission> queryWrapper = AdvancedFilterUtil.parse2QueryWrapper(Mission.class, boardDTO.getFields(),boardDTO.getExpress(),boardDTO.getOrderBy());
        List<Mission> missions = Mission.exec(queryWrapper, (page - 1) * size, size);
        List<MissionDTO> missionDTOList = missions.stream().map(MissionConvertMapper.INSTANCE::toDto).collect(Collectors.toList());
        BoardResponse.BoardData<MissionDTO> boardData = new BoardResponse.BoardData<>();
        boardData.setData(missionDTOList);
        boardData.setTotal(100L);
        boardData.setSize(missions.size());
        boardData.setPage(page);
        BoardResponse<MissionDTO> response = new BoardResponse<>();
        response.setData(boardData);
        response.setVersion(1L);
        response.setFields(boardDTO.getFields());
        return response;
    }


    private List<MissionRoleEnum> missionRole(Long uid, Long creator, Boolean follower, List<Long> receives) {
        List<MissionRoleEnum> missionRoleEnums = new ArrayList<>();
        if (uid.equals(creator)) {
            missionRoleEnums.add(MissionRoleEnum.OWNER);
        }
        if (Boolean.TRUE.equals(follower)) {
            missionRoleEnums.add(MissionRoleEnum.FOLLOWERS);
        }
        if (receives.contains(uid)) {
            missionRoleEnums.add(MissionRoleEnum.PARTNER);
        }
        return missionRoleEnums;
    }
}
