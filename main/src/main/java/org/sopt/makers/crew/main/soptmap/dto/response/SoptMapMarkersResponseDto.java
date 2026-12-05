package org.sopt.makers.crew.main.soptmap.dto.response;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(name = "SoptMapMarkersResponseDto", description = "솝맵 지도 마커 조회 응답 Dto")
public record SoptMapMarkersResponseDto(
	@Schema(description = "좌표가 있는 장소의 마커 목록 (좌표 없는 장소는 제외)") @NotNull List<SoptMapMarkerDto> markers) {

	public static SoptMapMarkersResponseDto of(List<SoptMapMarkerDto> markers) {
		return new SoptMapMarkersResponseDto(markers);
	}
}
