package org.sopt.makers.crew.main.soptmap.service;

import org.sopt.makers.crew.main.soptmap.dto.CreateSoptMapResponseDto;
import org.sopt.makers.crew.main.soptmap.service.dto.CreateSoptMapDto;
import org.sopt.makers.crew.main.soptmap.service.dto.SoptMapLocation;
import org.sopt.makers.crew.main.soptmap.service.dto.UpdateSoptMapDto;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

/**
 * 솝맵 등록/수정 진입점
 * 위치 산출(외부 API 호출)은 트랜잭션 밖에서 먼저 수행하고, 저장만 SoptMapService의 트랜잭션에서 처리한다.
 */
@Service
@RequiredArgsConstructor
public class SoptMapCommandFacade {

	private final SoptMapService soptMapService;
	private final SoptMapLocationManager soptMapLocationManager;

	public CreateSoptMapResponseDto createSoptMap(Integer userId, CreateSoptMapDto dto) {
		SoptMapLocation location = soptMapLocationManager.locate(dto.getRoadAddress());
		return soptMapService.createSoptMap(userId, dto, location);
	}

	public Long updateSoptMap(Integer userId, Long soptMapId, UpdateSoptMapDto dto) {
		SoptMapLocation location = null;
		if (soptMapService.needsLocationUpdate(userId, soptMapId, dto.getRoadAddress())) {
			location = soptMapLocationManager.locate(dto.getRoadAddress());
		}
		return soptMapService.updateSoptMap(userId, soptMapId, dto, location);
	}
}
