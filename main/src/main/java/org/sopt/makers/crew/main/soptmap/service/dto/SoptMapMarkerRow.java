package org.sopt.makers.crew.main.soptmap.service.dto;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import org.sopt.makers.crew.main.entity.soptmap.MapTag;

/**
 * 지도 마커 조회용 경량 projection
 * map_tags(jsonb)는 텍스트(예: ["CAFE"])로 받아 변환한다.
 */
public record SoptMapMarkerRow(Long id, String placeName, String mapTagsJson, BigDecimal latitude, BigDecimal longitude) {

	public boolean hasCoordinate() {
		return latitude != null && longitude != null;
	}

	public List<MapTag> mapTags() {
		if (mapTagsJson == null || mapTagsJson.isBlank()) {
			return List.of();
		}
		return Arrays.stream(mapTagsJson.replaceAll("[\\[\\]\"\\s]", "").split(","))
			.filter(tag -> !tag.isEmpty())
			.flatMap(tag -> Arrays.stream(MapTag.values()).filter(mapTag -> mapTag.name().equals(tag)))
			.toList(); // 알 수 없는 값(예: null)은 건너뛴다. 한 행 때문에 전체 마커 응답이 실패하지 않도록
	}
}
