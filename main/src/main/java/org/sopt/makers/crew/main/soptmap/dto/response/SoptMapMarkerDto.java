package org.sopt.makers.crew.main.soptmap.dto.response;

import java.math.BigDecimal;
import java.util.List;

import org.sopt.makers.crew.main.entity.soptmap.MapTag;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "SoptMapMarkerDto", description = "솝맵 지도 마커")
public record SoptMapMarkerDto(
	@Schema(description = "솝맵 ID", example = "997") Long id,
	@Schema(description = "장소 태그 (핀 구분용)", example = "[\"CAFE\"]") List<MapTag> mapTags,
	@Schema(description = "위도", example = "37.5571000") BigDecimal latitude,
	@Schema(description = "경도", example = "126.9245000") BigDecimal longitude,
	@Schema(description = "같은 조건의 목록에서의 순번 (0부터 시작). 페이지 = order / take + 1", example = "23")
	int order) {
}
