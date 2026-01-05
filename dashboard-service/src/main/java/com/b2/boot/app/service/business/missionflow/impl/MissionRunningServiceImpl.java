package com.b2.boot.app.service.business.missionflow.impl;

import com.bee.core.domain.B2Exception;
import com.bee.core.utils.DateUtil;
import com.bee.core.utils.MapperUtil;
import com.bee.core.utils.SessionUtil;
import com.b2.boot.app.service.business.missionflow.IMissionRunningService;
import com.b2.boot.app.domain.missions.po.Mission;
import com.b2.boot.app.Infrastructure.dto.MissionDTO;
import com.b2.boot.app.Infrastructure.enums.MissionHandleEnum;
import com.b2.boot.app.Infrastructure.enums.MissionStatusEnum;
import com.b2.boot.app.Infrastructure.mapper.MissionConvertMapper;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;

@Service
public class MissionRunningServiceImpl implements IMissionRunningService {
    @Override
    public MissionDTO handle(String mid, Long version, MissionHandleEnum handleEnum) {
        Mission mission = Mission.one(mid, () -> new B2Exception("未查询到匹配数据"));
        versionCheck(version, mission.getVersion());
        switch (handleEnum) {
            case START:
                handleMissionStart(mission);
                break;
            case FINISH:
                handleMissionFinish(mission);
                break;
            case END:
                handleMissionAccepting(mission);
                break;
            case STOP:
                handleMissionStop(mission);
                break;
            case QUIT:
                handleMissionQuit(mission);
                break;
            case DELETE:
                handleMissionDelete(mission);
                break;
            case RESTART:
                handleMissionRestart(mission);
                break;
            default:
                throw new B2Exception("未支持该操作");
        }
        return MissionConvertMapper.INSTANCE.toDto(mission);
    }

    @Override
    public MissionDTO expedited(String mid) {
        Mission mission = Mission.one(mid, () -> new B2Exception("未查询到匹配数据"));
        Long expeditingTime = mission.getExpeditingTime();
        if (expeditingTime != null && expeditingTime <= DateUtil.now() - 4 * 3600) {
            throw new B2Exception("您的加急太频繁~");
        }
        mission.setExpeditingTime(DateUtil.now());
        Mission.update(mission, () -> new B2Exception("操作失败，请刷新后重试"));
        // 通知receives
        return MissionConvertMapper.INSTANCE.toDto(mission);
    }

    private void handleMissionStart(Mission mission) {
        Integer status = mission.getStatus();
        if (!(MissionStatusEnum.CREATED.getCode().equals(status) || MissionStatusEnum.RUNNING.getCode().equals(status))) {
            throw new B2Exception("操作异常，当前状态不支持启动");
        }
        List<Long> receives = MapperUtil.string2List(mission.getReceives(), Long.class);
        if (receives.isEmpty()) {
            throw new B2Exception("请先分配任务");
        }
        if (!receives.contains(SessionUtil.uid())) {
            throw new B2Exception("您无法执行该操作，请先刷新检查");
        }
        List<Long> runners = MapperUtil.string2List(mission.getRunners(), Long.class);
        if (runners.contains(SessionUtil.uid())) {
            throw new B2Exception("您已执行该操作，请勿重复操作");
        }
        runners.add(SessionUtil.uid());
        String newRunners = MapperUtil.list2String(runners);
        mission.setStatus(MissionStatusEnum.RUNNING.getCode());
        mission.setRunners(newRunners);
        Mission.update(mission, () -> new B2Exception("操作失败，请刷新后重试"));
    }

    private void handleMissionFinish(Mission mission) {
        Integer status = mission.getStatus();
        if (!MissionStatusEnum.RUNNING.getCode().equals(status)) {
            throw new B2Exception("操作异常，当前状态不支持完成");
        }
        List<Long> runners = MapperUtil.string2List(mission.getRunners(), Long.class);
        if (!runners.contains(SessionUtil.uid())) {
            throw new B2Exception("您无法执行该操作，请先开启任务");
        }
        List<Long> finishers = MapperUtil.string2List(mission.getFinishers(), Long.class);
        if (finishers.contains(SessionUtil.uid())) {
            throw new B2Exception("您已执行该操作，请勿重复操作");
        }
        finishers.add(SessionUtil.uid());
        List<Long> receives = MapperUtil.string2List(mission.getReceives(), Long.class);
        if (new HashSet<>(finishers).equals(new HashSet<>(receives))) {
            mission.setStatus(MissionStatusEnum.FINISHED.getCode());
        }
        mission.setFinishers(MapperUtil.list2String(finishers));
        Mission.update(mission, () -> new B2Exception("操作失败，请刷新后重试"));
    }

    private void handleMissionAccepting(Mission mission) {
        Integer status = mission.getStatus();
        if (!MissionStatusEnum.FINISHED.getCode().equals(status)) {
            throw new B2Exception("操作异常，当前状态不支持验收");
        }
        if (!SessionUtil.uid().equals(mission.getCreator())) {
            throw new B2Exception("您无法执行该操作，请联系创建者");
        }
        mission.setStatus(MissionStatusEnum.END.getCode());
        Mission.update(mission, () -> new B2Exception("操作失败，请刷新后重试"));
    }

    private void handleMissionStop(Mission mission) {
        Integer status = mission.getStatus();
        if (MissionStatusEnum.DELETED.getCode().equals(status) || MissionStatusEnum.QUIT.getCode().equals(status)) {
            throw new B2Exception("操作异常，当前状态不支持停止");
        }
        if (!SessionUtil.uid().equals(mission.getCreator())) {
            throw new B2Exception("您无法执行该操作，请联系创建者");
        }
        mission.setStatus(MissionStatusEnum.STOP.getCode());
        Mission.update(mission, () -> new B2Exception("操作失败，请刷新后重试"));
    }

    private void handleMissionRestart(Mission mission) {
        Integer status = mission.getStatus();
        if (!(MissionStatusEnum.STOP.getCode().equals(status) || MissionStatusEnum.QUIT.getCode().equals(status))) {
            throw new B2Exception("操作异常，当前状态不支持重启");
        }
        if (!SessionUtil.uid().equals(mission.getCreator())) {
            throw new B2Exception("您无法执行该操作，请联系创建者");
        }
        mission.setStatus(MissionStatusEnum.CREATED.getCode());
        Mission.update(mission, () -> new B2Exception("操作失败，请刷新后重试"));
    }

    private void handleMissionQuit(Mission mission) {
        Integer status = mission.getStatus();
        if (!MissionStatusEnum.STOP.getCode().equals(status)) {
            throw new B2Exception("操作异常，当前状态不支持取消");
        }
        if (!SessionUtil.uid().equals(mission.getCreator())) {
            throw new B2Exception("您无法执行该操作，请联系创建者");
        }
        mission.setStatus(MissionStatusEnum.QUIT.getCode());
        Mission.update(mission, () -> new B2Exception("操作失败，请刷新后重试"));
    }

    private void handleMissionDelete(Mission mission) {
        Integer status = mission.getStatus();
        if (!MissionStatusEnum.QUIT.getCode().equals(status)) {
            throw new B2Exception("操作异常，当前状态不支持删除");
        }
        if (!SessionUtil.uid().equals(mission.getCreator())) {
            throw new B2Exception("您无法执行该操作，请联系创建者");
        }
        mission.setStatus(MissionStatusEnum.DELETED.getCode());
        Mission.update(mission, () -> new B2Exception("操作失败，请刷新后重试"));
    }
}
