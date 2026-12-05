package org.sopt.makers.crew.main.soptmap.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.sopt.makers.crew.main.admin.v2.service.AdminService;
import org.sopt.makers.crew.main.entity.soptmap.MapTag;
import org.sopt.makers.crew.main.entity.soptmap.SoptMap;
import org.sopt.makers.crew.main.entity.soptmap.repository.EventGiftRepository;
import org.sopt.makers.crew.main.entity.soptmap.repository.SoptMapRepository;
import org.sopt.makers.crew.main.global.exception.ForbiddenException;
import org.sopt.makers.crew.main.global.util.DataConverter;
import org.sopt.makers.crew.main.soptmap.service.dto.CreateSoptMapDto;
import org.sopt.makers.crew.main.soptmap.service.dto.SoptMapLocation;
import org.sopt.makers.crew.main.soptmap.service.dto.UpdateSoptMapDto;

@ExtendWith(MockitoExtension.class)
class SoptMapServiceLocationTest {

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

	private static final String ADDRESS = "서울특별시 마포구 동교로 156-12";
	private static final BigDecimal LAT = new BigDecimal("37.5571000");
	private static final BigDecimal LNG = new BigDecimal("126.9245000");

	private CreateSoptMapDto createDto() {
		return CreateSoptMapDto.builder()
			.placeName("카페").tags(List.of(MapTag.CAFE)).description("좋아요")
			.roadAddress("서울 마포구 동교로 156-12").kakaoPlaceName("홍대 카페")
			.build();
	}

	private UpdateSoptMapDto updateDto(String roadAddress) {
		return UpdateSoptMapDto.builder()
			.placeName("카페").tags(List.of(MapTag.CAFE)).description("수정")
			.roadAddress(roadAddress)
			.build();
	}

	private SoptMap located() {
		SoptMap soptMap = SoptMap.create(1, createDto());
		soptMap.updateLocation(ADDRESS, LAT, LNG, List.of(131L));
		return soptMap;
	}

	@Test
	@DisplayName("등록 시 전달받은 위치(정규화 주소, 좌표, 주변 역)를 저장한다")
	void createWithLocation() {
		given(soptMapRepository.save(any())).willAnswer(inv -> inv.getArgument(0));

		soptMapService.createSoptMap(1, createDto(), new SoptMapLocation(ADDRESS, LAT, LNG, List.of(131L, 130L)));

		ArgumentCaptor<SoptMap> captor = ArgumentCaptor.forClass(SoptMap.class);
		then(soptMapRepository).should().save(captor.capture());
		SoptMap saved = captor.getValue();
		assertThat(saved.getRoadAddress()).isEqualTo(ADDRESS);
		assertThat(saved.getLatitude()).isEqualTo(LAT);
		assertThat(saved.getNearbyStationIds()).containsExactly(131L, 130L);
		assertThat(saved.getKakaoPlaceName()).isEqualTo("홍대 카페");
	}

	@Test
	@DisplayName("좌표가 없는 위치로도 등록된다")
	void createWithoutCoordinate() {
		given(soptMapRepository.save(any())).willAnswer(inv -> inv.getArgument(0));

		soptMapService.createSoptMap(1, createDto(), new SoptMapLocation(ADDRESS, null, null, List.of()));

		ArgumentCaptor<SoptMap> captor = ArgumentCaptor.forClass(SoptMap.class);
		then(soptMapRepository).should().save(captor.capture());
		assertThat(captor.getValue().hasCoordinate()).isFalse();
		assertThat(captor.getValue().getRoadAddress()).isEqualTo(ADDRESS);
	}

	@Test
	@DisplayName("주소가 같고 좌표가 있으면 위치를 다시 산출하지 않는다")
	void noLocationUpdateWhenSame() {
		given(soptMapRepository.findById(10L)).willReturn(Optional.of(located()));

		assertThat(soptMapService.needsLocationUpdate(1, 10L, ADDRESS)).isFalse();
	}

	@Test
	@DisplayName("주소가 바뀌었거나 좌표가 없으면 위치를 다시 산출한다")
	void needsLocationUpdate() {
		given(soptMapRepository.findById(10L)).willReturn(Optional.of(located()));
		assertThat(soptMapService.needsLocationUpdate(1, 10L, "서울 강남구 강남대로 396")).isTrue();

		SoptMap legacy = SoptMap.create(1, createDto());
		given(soptMapRepository.findById(11L)).willReturn(Optional.of(legacy));
		assertThat(soptMapService.needsLocationUpdate(1, 11L, ADDRESS)).isTrue();
	}

	@Test
	@DisplayName("다른 사람의 솝맵이면 위치 산출 전에 권한 오류가 난다")
	void needsLocationUpdateForbidden() {
		given(soptMapRepository.findById(10L)).willReturn(Optional.of(located()));

		assertThatThrownBy(() -> soptMapService.needsLocationUpdate(2, 10L, ADDRESS))
			.isInstanceOf(ForbiddenException.class);
	}

	@Test
	@DisplayName("수정 시 location이 null이면 위치는 그대로 둔다")
	void updateWithoutLocation() {
		SoptMap soptMap = located();
		given(soptMapRepository.findById(10L)).willReturn(Optional.of(soptMap));

		soptMapService.updateSoptMap(1, 10L, updateDto(ADDRESS), null);

		assertThat(soptMap.getDescription()).isEqualTo("수정");
		assertThat(soptMap.getLatitude()).isEqualTo(LAT);
		assertThat(soptMap.getNearbyStationIds()).containsExactly(131L);
	}

	@Test
	@DisplayName("좌표 보완은 좌표를 얻은 경우에만 반영한다")
	void applyBackfilledLocation() {
		SoptMap soptMap = SoptMap.create(1, createDto());
		given(soptMapRepository.findById(10L)).willReturn(Optional.of(soptMap));

		assertThat(soptMapService.applyBackfilledLocation(10L, new SoptMapLocation(ADDRESS, null, null, List.of())))
			.isFalse();
		assertThat(soptMapService.applyBackfilledLocation(10L, new SoptMapLocation(ADDRESS, LAT, LNG, List.of(1L))))
			.isTrue();
		assertThat(soptMap.hasCoordinate()).isTrue();
	}
}
