package com.b2.boot.app.service.business.missionflow;

import com.b2.boot.app.Infrastructure.dto.MissionDTO;
import com.b2.boot.app.Infrastructure.enums.MissionHandleEnum;

public interface IMissionRunningService {

    MissionDTO handle(String mid, Long version, MissionHandleEnum handleEnum);

    MissionDTO expedited(String mid);
}
