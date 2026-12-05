package org.sopt.makers.crew.main.soptmap.service;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.sopt.makers.crew.main.entity.soptmap.MapTag;
import org.sopt.makers.crew.main.soptmap.service.dto.CreateSoptMapDto;
import org.sopt.makers.crew.main.soptmap.service.dto.SoptMapLocation;
import org.sopt.makers.crew.main.soptmap.service.dto.UpdateSoptMapDto;

class SoptMapCommandFacadeTest {

	private final SoptMapService soptMapService = mock(SoptMapService.class);
	private final SoptMapLocationManager locationManager = mock(SoptMapLocationManager.class);
	private final SoptMapCommandFacade facade = new SoptMapCommandFacade(soptMapService, locationManager);

	private static final String ADDRESS = "서울 마포구 동교로 156-12";
	private final SoptMapLocation location = new SoptMapLocation(ADDRESS, null, null, List.of());

	@Test
	@DisplayName("등록: 위치를 먼저 산출한 뒤 저장한다")
	void create() {
		CreateSoptMapDto dto = CreateSoptMapDto.builder().placeName("카페").tags(List.of(MapTag.CAFE))
			.roadAddress(ADDRESS).build();
		given(locationManager.locate(ADDRESS)).willReturn(location);

		facade.createSoptMap(1, dto);

		var order = inOrder(locationManager, soptMapService);
		order.verify(locationManager).locate(ADDRESS);
		order.verify(soptMapService).createSoptMap(1, dto, location);
	}

	@Test
	@DisplayName("수정: 위치 갱신이 필요 없으면 외부 API를 호출하지 않는다")
	void updateWithoutLocation() {
		UpdateSoptMapDto dto = UpdateSoptMapDto.builder().roadAddress(ADDRESS).build();
		given(soptMapService.needsLocationUpdate(1, 10L, ADDRESS)).willReturn(false);

		facade.updateSoptMap(1, 10L, dto);

		then(locationManager).shouldHaveNoInteractions();
		then(soptMapService).should().updateSoptMap(1, 10L, dto, null);
	}

	@Test
	@DisplayName("수정: 위치 갱신이 필요하면 산출해서 넘긴다")
	void updateWithLocation() {
		UpdateSoptMapDto dto = UpdateSoptMapDto.builder().roadAddress(ADDRESS).build();
		given(soptMapService.needsLocationUpdate(1, 10L, ADDRESS)).willReturn(true);
		given(locationManager.locate(ADDRESS)).willReturn(location);

		facade.updateSoptMap(1, 10L, dto);

		then(soptMapService).should().updateSoptMap(eq(1), eq(10L), eq(dto), eq(location));
	}
}
