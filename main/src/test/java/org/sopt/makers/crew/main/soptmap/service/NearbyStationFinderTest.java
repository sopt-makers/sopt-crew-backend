package org.sopt.makers.crew.main.soptmap.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.sopt.makers.crew.main.entity.soptmap.SubwayStation;
import org.sopt.makers.crew.main.entity.soptmap.repository.SubwayStationRepository;
import org.springframework.test.util.ReflectionTestUtils;

class NearbyStationFinderTest {

	private final SubwayStationRepository repository = mock(SubwayStationRepository.class);
	private final NearbyStationFinder finder = new NearbyStationFinder(repository);

	// 홍대입구역 부근 기준점
	private static final BigDecimal LAT = new BigDecimal("37.5571");
	private static final BigDecimal LNG = new BigDecimal("126.9245");

	private SubwayStation station(long id, String lat, String lng) {
		SubwayStation station = SubwayStation.builder().name("역" + id).lines(List.of()).build();
		ReflectionTestUtils.setField(station, "id", id);
		ReflectionTestUtils.setField(station, "latitude", new BigDecimal(lat));
		ReflectionTestUtils.setField(station, "longitude", new BigDecimal(lng));
		return station;
	}

	@Test
	@DisplayName("반경 1km 이내 역을 가까운 순으로 최대 2개 반환한다")
	void nearest() {
		given(repository.findAllByLatitudeBetweenAndLongitudeBetween(any(), any(), any(), any()))
			.willReturn(List.of(
				station(1, "37.5630", "126.9245"),  // 약 650m
				station(2, "37.5575", "126.9245"),  // 약 45m
				station(3, "37.5600", "126.9245"),  // 약 320m
				station(4, "37.5680", "126.9245")   // 약 1.2km (반경 밖)
			));

		assertThat(finder.findNearbyStationIds(LAT, LNG)).containsExactly(2L, 3L);
	}

	@Test
	@DisplayName("반경 안에 역이 없으면 빈 목록을 반환한다")
	void none() {
		given(repository.findAllByLatitudeBetweenAndLongitudeBetween(any(), any(), any(), any()))
			.willReturn(List.of(station(4, "37.5680", "126.9245")));

		assertThat(finder.findNearbyStationIds(LAT, LNG)).isEmpty();
	}

	@Test
	@DisplayName("좌표가 없으면 조회하지 않고 빈 목록을 반환한다")
	void noCoordinate() {
		assertThat(finder.findNearbyStationIds(null, LNG)).isEmpty();
		then(repository).shouldHaveNoInteractions();
	}

	@Test
	@DisplayName("거리 계산: 위도 0.01도 차이는 약 1.11km")
	void distance() {
		double d = NearbyStationFinder.distanceMeters(37.0, 127.0, 37.01, 127.0);
		assertThat(d).isCloseTo(1112, within(5.0));
	}
}
