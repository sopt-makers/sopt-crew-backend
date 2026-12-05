package org.sopt.makers.crew.main.soptmap.dto.response;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.*;

import java.math.BigDecimal;
import java.util.List;

import org.sopt.makers.crew.main.entity.soptmap.MapTag;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 좌표가 있는 장소만 마커로 내려가므로 모든 필드가 항상 값이 있다.
 */
@Schema(name = "SoptMapMarkerDto", description = "솝맵 지도 마커")
public record SoptMapMarkerDto(
	@Schema(description = "솝맵 ID", example = "997", requiredMode = REQUIRED)
	Long id,
	@Schema(description = "장소 이름 (마커 하단 표시용)", example = "카페온더플랜", requiredMode = REQUIRED)
	String placeName,
	@Schema(description = "장소 태그 (핀 구분용)", example = "[\"CAFE\"]", requiredMode = REQUIRED)
	List<MapTag> mapTags,
	@Schema(description = "위도", example = "37.5571000", requiredMode = REQUIRED)
	BigDecimal latitude,
	@Schema(description = "경도", example = "126.9245000", requiredMode = REQUIRED)
	BigDecimal longitude,
	@Schema(description = "같은 조건의 목록에서의 순번 (0부터 시작). 페이지 = order / take + 1", example = "23", requiredMode = REQUIRED)
	int order) {
}
