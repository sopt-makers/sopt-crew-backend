package org.sopt.makers.crew.main.soptmap.dto.response;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.*;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "SoptMapMarkersResponseDto", description = "솝맵 지도 마커 조회 응답 Dto")
public record SoptMapMarkersResponseDto(
	@Schema(description = "좌표가 있는 장소의 마커 목록 (좌표 없는 장소는 제외, 없으면 빈 배열)", requiredMode = REQUIRED)
	List<SoptMapMarkerDto> markers) {

	public static SoptMapMarkersResponseDto of(List<SoptMapMarkerDto> markers) {
		return new SoptMapMarkersResponseDto(markers);
	}
}
