package org.sopt.makers.crew.main.soptmap.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.sopt.makers.crew.main.admin.v2.service.AdminService;
import org.sopt.makers.crew.main.entity.soptmap.MapTag;
import org.sopt.makers.crew.main.entity.soptmap.SubwayStation;
import org.sopt.makers.crew.main.entity.soptmap.repository.EventGiftRepository;
import org.sopt.makers.crew.main.entity.soptmap.repository.SoptMapRepository;
import org.sopt.makers.crew.main.global.util.DataConverter;
import org.sopt.makers.crew.main.soptmap.dto.SortType;
import org.sopt.makers.crew.main.soptmap.dto.response.SoptMapMarkerDto;
import org.sopt.makers.crew.main.soptmap.dto.response.SoptMapMarkersResponseDto;
import org.sopt.makers.crew.main.soptmap.service.dto.SoptMapMarkerRow;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class SoptMapServiceMarkerTest {

	@Mock
	private SoptMapRepository soptMapRepository;
	@Mock
	private MapRecommendManager mapRecommendManager;
	@Mock
	private SubwayStationManager subwayStationManager;
	@Mock
	private AdminService adminService;
	@Mock
	private DataConverter dataConverter;
	@Mock
	private EventGiftRepository eventGiftRepository;

	@InjectMocks
	private SoptMapService soptMapService;

	private SoptMapMarkerRow soptMap(long id, MapTag tag, boolean withCoordinate) {
		return new SoptMapMarkerRow(id, "장소" + id, "[\"" + tag.name() + "\"]",
			withCoordinate ? new BigDecimal("37.5") : null,
			withCoordinate ? new BigDecimal("127.0") : null);
	}

	@Test
	@DisplayName("좌표 있는 장소만 마커로 내려주고, 순번은 좌표 없는 장소까지 포함해 매긴다")
	void markersWithOrder() {
		given(soptMapRepository.findAllForMarkers(null, SortType.LATEST, null)).willReturn(List.of(
			soptMap(30, MapTag.CAFE, true),           // order 0
			soptMap(29, MapTag.FOOD, false),          // order 1 (기존 장소, 좌표 없음)
			soptMap(28, MapTag.ACCOMMODATION, true)   // order 2
		));

		SoptMapMarkersResponseDto result = soptMapService.getSoptMapMarkers(null, SortType.LATEST, null);

		assertThat(result.markers())
			.extracting(SoptMapMarkerDto::id, SoptMapMarkerDto::order)
			.containsExactly(tuple(30L, 0), tuple(28L, 2));
		assertThat(result.markers().get(1).mapTags()).containsExactly(MapTag.ACCOMMODATION);
		assertThat(result.markers().get(1).placeName()).isEqualTo("장소28");
	}

	@Test
	@DisplayName("지하철역 검색어로 찾은 역이 있으면 해당 역 ID로 필터링한다")
	void filterByStation() {
		SubwayStation station = SubwayStation.builder().name("강남").lines(List.of()).build();
		ReflectionTestUtils.setField(station, "id", 116L);
		given(subwayStationManager.searchByKeyword("강남")).willReturn(List.of(station));
		given(soptMapRepository.findAllForMarkers(List.of(MapTag.CAFE), SortType.POPULAR, List.of(116L)))
			.willReturn(List.of(soptMap(1, MapTag.CAFE, true)));

		SoptMapMarkersResponseDto result =
			soptMapService.getSoptMapMarkers(List.of(MapTag.CAFE), SortType.POPULAR, "강남");

		assertThat(result.markers()).hasSize(1);
	}

	@Test
	@DisplayName("지하철역 검색어에 해당하는 역이 없으면 빈 목록을 반환한다")
	void noStation() {
		given(subwayStationManager.searchByKeyword("없는역")).willReturn(List.of());

		SoptMapMarkersResponseDto result = soptMapService.getSoptMapMarkers(null, SortType.LATEST, "없는역");

		assertThat(result.markers()).isEmpty();
		then(soptMapRepository).should(never()).findAllForMarkers(any(), any(), any());
	}

	@Test
	@DisplayName("태그 값이 비정상([null])인 행이 있어도 전체 마커 조회가 실패하지 않는다")
	void invalidTag() {
		given(soptMapRepository.findAllForMarkers(null, SortType.LATEST, null)).willReturn(List.of(
			new SoptMapMarkerRow(1L, "장소1", "[null]", new BigDecimal("37.5"), new BigDecimal("127.0")),
			soptMap(2, MapTag.CAFE, true)));

		SoptMapMarkersResponseDto result = soptMapService.getSoptMapMarkers(null, SortType.LATEST, null);

		assertThat(result.markers()).hasSize(2);
		assertThat(result.markers().get(0).mapTags()).isEmpty();
	}
}
