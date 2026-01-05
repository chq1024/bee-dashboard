package com.b2.boot.app.domain.missions.service;

import com.b2.boot.app.Infrastructure.dto.BoardResponse;
import com.b2.boot.app.Infrastructure.dto.MissionDTO;

public interface IMissionService {

    MissionDTO create(MissionDTO missionDTO);

    MissionDTO editor(String mid,MissionDTO missionDTO);

    BoardResponse<MissionDTO> overview(String bid, Long page, Long size);
}
