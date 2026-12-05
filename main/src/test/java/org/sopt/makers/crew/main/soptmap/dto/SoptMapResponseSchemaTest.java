package org.sopt.makers.crew.main.soptmap.dto;

import static org.assertj.core.api.Assertions.*;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.sopt.makers.crew.main.soptmap.dto.response.SoptMapGetAllDto;
import org.sopt.makers.crew.main.soptmap.dto.response.SoptMapMarkersResponseDto;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.media.Schema;

/**
 * FE가 Swagger 스키마로 타입을 생성하므로, 응답 필드의 required/nullable 표시를 검증한다.
 */
@SuppressWarnings("rawtypes")
class SoptMapResponseSchemaTest {

	private Map<String, Schema> schemasOf(Class<?> type) {
		return ModelConverters.getInstance().readAll(type);
	}

	private Set<String> nullableFields(Schema<?> schema) {
		return ((Map<String, Schema>)schema.getProperties()).entrySet().stream()
			.filter(e -> Boolean.TRUE.equals(e.getValue().getNullable()))
			.map(Map.Entry::getKey)
			.collect(Collectors.toSet());
	}

	@Test
	@DisplayName("목록 응답: 모든 필드는 required, 값이 없을 수 있는 필드만 nullable")
	void listSchema() {
		Map<String, Schema> schemas = schemasOf(SoptMapGetAllDto.class);

		Schema<?> wrapper = schemas.get("SoptMapGetAllDto");
		assertThat(wrapper.getRequired()).containsExactlyInAnyOrder("soptMaps", "meta");

		Schema<?> item = schemas.get("SoptMapListResponseDto");
		assertThat(item.getRequired()).containsExactlyInAnyOrderElementsOf(item.getProperties().keySet());
		assertThat(nullableFields(item)).containsExactlyInAnyOrder(
			"description", "kakaoLink", "naverLink", "creatorName",
			"goodPoint", "badPoint", "capacity", "totalPrice", "nights", "reservationLink",
			"roadAddress", "detailAddress", "kakaoPlaceName", "latitude", "longitude");

		Schema<?> meta = schemas.get("PageMetaDto");
		assertThat(meta.getRequired()).containsExactlyInAnyOrderElementsOf(meta.getProperties().keySet());
	}

	@Test
	@DisplayName("마커 응답: 모든 필드가 required이고 nullable 필드가 없다")
	void markerSchema() {
		Map<String, Schema> schemas = schemasOf(SoptMapMarkersResponseDto.class);

		assertThat(schemas.get("SoptMapMarkersResponseDto").getRequired()).containsExactly("markers");

		Schema<?> marker = schemas.get("SoptMapMarkerDto");
		assertThat(marker.getProperties().keySet())
			.containsExactlyInAnyOrder("id", "placeName", "mapTags", "latitude", "longitude", "order");
		assertThat(marker.getRequired()).containsExactlyInAnyOrderElementsOf(marker.getProperties().keySet());
		assertThat(nullableFields(marker)).isEmpty();
	}
}
