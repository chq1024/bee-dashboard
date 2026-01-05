package com.b2.boot.app.application.api;

import com.b2.boot.core.annotions.validategroup.B2CreateGroup;
import com.b2.boot.core.annotions.validategroup.B2UpdateGroup;
import com.b2.boot.app.Infrastructure.dto.BoardResponse;
import com.b2.boot.app.Infrastructure.dto.MissionDTO;
import com.b2.boot.app.Infrastructure.enums.MissionHandleEnum;
import com.b2.boot.app.Infrastructure.form.MissionHandleRequest;
import com.b2.boot.app.Infrastructure.form.MissionRequest;
import com.b2.boot.app.Infrastructure.form.PageRequest;
import com.b2.boot.app.Infrastructure.mapper.MissionConvertMapper;
import com.b2.boot.app.service.business.missionflow.IMissionRunningService;
import com.b2.boot.app.domain.missions.service.IMissionService;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/mission")
public class MissionController {

    private IMissionService missionService;
    private IMissionRunningService missionRunningService;

    @Autowired
    public void setMissionService(IMissionService missionService) {
        this.missionService = missionService;
    }

    @Autowired
    public void setMissionRunningService(IMissionRunningService missionRunningService) {
        this.missionRunningService = missionRunningService;
    }

    @PostMapping("")
    public MissionDTO create(@Validated(B2CreateGroup.class) @RequestBody MissionRequest request) {
        return missionService.create(MissionConvertMapper.INSTANCE.req2Dto(request));
    }

    @PutMapping("/{mid}")
    public MissionDTO editor(@PathVariable("mid") @NotEmpty(message = "参数缺失:任务ID不能为空") String mid, @Validated(B2UpdateGroup.class) @RequestBody MissionRequest request) {
        return missionService.editor(mid, MissionConvertMapper.INSTANCE.req2Dto(request));
    }

    @GetMapping("/board/{mid}")
    public BoardResponse<MissionDTO> editor(@PathVariable("mid") @NotEmpty(message = "请检查参数") String mid, @RequestBody @Validated PageRequest request) {
        return missionService.overview(mid, request.getPage(),request.getSize());
    }

    @PostMapping("/handle/{mid}")
    public MissionDTO handle(@PathVariable("mid") @NotEmpty(message = "请检查操作") String mid, @Validated @RequestBody MissionHandleRequest request) {
        MissionHandleEnum missionHandleEnum = MissionHandleEnum.valueByName(request.getName().toLowerCase(), () -> new B2Exception("参数异常"));
        return missionRunningService.handle(mid, request.getVersion(), missionHandleEnum);
    }
}
