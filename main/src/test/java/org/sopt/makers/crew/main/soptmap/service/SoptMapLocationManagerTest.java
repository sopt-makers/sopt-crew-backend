package org.sopt.makers.crew.main.soptmap.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.sopt.makers.crew.main.soptmap.service.dto.PlaceLocation;
import org.sopt.makers.crew.main.soptmap.service.dto.SoptMapLocation;

class SoptMapLocationManagerTest {

	private final PlaceLocationResolver resolver = mock(PlaceLocationResolver.class);
	private final NearbyStationFinder finder = mock(NearbyStationFinder.class);
	private final SoptMapLocationManager manager = new SoptMapLocationManager(resolver, finder);

	@Test
	@DisplayName("좌표를 얻으면 주변 지하철역까지 산출한다")
	void withCoordinate() {
		BigDecimal lat = new BigDecimal("37.5");
		BigDecimal lng = new BigDecimal("127.0");
		given(resolver.resolve("주소")).willReturn(new PlaceLocation("정규화 주소", lat, lng));
		given(finder.findNearbyStationIds(lat, lng)).willReturn(List.of(1L, 2L));

		SoptMapLocation result = manager.locate("주소");

		assertThat(result.roadAddress()).isEqualTo("정규화 주소");
		assertThat(result.nearbyStationIds()).containsExactly(1L, 2L);
	}

	@Test
	@DisplayName("좌표가 없으면 주변 지하철역을 조회하지 않는다")
	void withoutCoordinate() {
		given(resolver.resolve("주소")).willReturn(PlaceLocation.addressOnly("정규화 주소"));

		SoptMapLocation result = manager.locate("주소");

		assertThat(result.hasCoordinate()).isFalse();
		assertThat(result.nearbyStationIds()).isEmpty();
		then(finder).shouldHaveNoInteractions();
	}
}
