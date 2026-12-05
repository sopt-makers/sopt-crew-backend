package org.sopt.makers.crew.main.soptmap.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.sopt.makers.crew.main.soptmap.service.dto.SoptMapLocation;
import org.sopt.makers.crew.main.soptmap.service.dto.SoptMapLocationBackfillResult;
import org.sopt.makers.crew.main.soptmap.service.dto.SoptMapLocationTarget;

class SoptMapLocationBackfillServiceTest {

	private final SoptMapService soptMapService = mock(SoptMapService.class);
	private final SoptMapLocationManager locationManager = mock(SoptMapLocationManager.class);
	private final SoptMapLocationBackfillService service = new SoptMapLocationBackfillService(soptMapService,
		locationManager) {
		@Override
		void pause() {
			// 테스트에서는 대기하지 않는다.
		}
	};

	@Test
	@DisplayName("대상마다 위치를 산출해 반영하고, 실패한 ID를 모아 반환한다")
	void backfill() {
		given(soptMapService.findLocationBackfillTargets(50)).willReturn(List.of(
			new SoptMapLocationTarget(1L, "주소1"),
			new SoptMapLocationTarget(2L, "주소2"),
			new SoptMapLocationTarget(3L, "주소3")));
		SoptMapLocation ok = new SoptMapLocation("주소", new BigDecimal("37.5"), new BigDecimal("127.0"), List.of());
		SoptMapLocation fail = new SoptMapLocation("주소", null, null, List.of());
		given(locationManager.locate("주소1")).willReturn(ok);
		given(locationManager.locate("주소2")).willReturn(fail);
		given(locationManager.locate("주소3")).willThrow(new RuntimeException("boom"));
		given(soptMapService.applyBackfilledLocation(1L, ok)).willReturn(true);
		given(soptMapService.applyBackfilledLocation(2L, fail)).willReturn(false);

		SoptMapLocationBackfillResult result = service.backfill(50);

		assertThat(result.targets()).isEqualTo(3);
		assertThat(result.succeeded()).isEqualTo(1);
		assertThat(result.failedIds()).containsExactly(2L, 3L);
	}

	@Test
	@DisplayName("한 번에 처리하는 개수는 최대 200건으로 제한한다")
	void limit() {
		given(soptMapService.findLocationBackfillTargets(anyInt())).willReturn(List.of());

		service.backfill(10_000);

		then(soptMapService).should().findLocationBackfillTargets(SoptMapLocationBackfillService.MAX_LIMIT);
	}
}
