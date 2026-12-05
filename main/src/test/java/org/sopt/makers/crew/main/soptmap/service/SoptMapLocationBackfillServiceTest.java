package org.sopt.makers.crew.main.soptmap.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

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
		boolean pause() {
			return true; // 테스트에서는 대기하지 않는다.
		}
	};

	private final SoptMapLocation ok = new SoptMapLocation("주소", new BigDecimal("37.5"), new BigDecimal("127.0"),
		List.of());
	private final SoptMapLocation fail = new SoptMapLocation("주소", null, null, List.of());

	@Test
	@DisplayName("대상마다 위치를 산출해 조회 시점의 주소와 함께 반영하고, 실패한 ID를 모아 반환한다")
	void backfill() {
		given(soptMapService.findLocationBackfillTargets(null, 50)).willReturn(List.of(
			new SoptMapLocationTarget(1L, "주소1"),
			new SoptMapLocationTarget(2L, "주소2"),
			new SoptMapLocationTarget(3L, "주소3")));
		given(locationManager.locate("주소1")).willReturn(ok);
		given(locationManager.locate("주소2")).willReturn(fail);
		given(locationManager.locate("주소3")).willThrow(new RuntimeException("boom"));
		given(soptMapService.applyBackfilledLocation(1L, "주소1", ok)).willReturn(true);
		given(soptMapService.applyBackfilledLocation(2L, "주소2", fail)).willReturn(false);

		SoptMapLocationBackfillResult result = service.backfill(null, 50);

		assertThat(result.targets()).isEqualTo(3);
		assertThat(result.succeeded()).isEqualTo(1);
		assertThat(result.failedIds()).containsExactly(2L, 3L);
		assertThat(result.nextCursor()).isNull(); // limit보다 적게 조회됨 → 남은 대상 없음
		assertThat(result.interrupted()).isFalse();
	}

	@Test
	@DisplayName("대상이 limit만큼 꽉 차면 마지막 ID를 다음 커서로 돌려주고, 커서 이후부터 조회한다")
	void cursor() {
		given(soptMapService.findLocationBackfillTargets(10L, 2)).willReturn(List.of(
			new SoptMapLocationTarget(11L, "주소11"),
			new SoptMapLocationTarget(12L, "주소12")));
		given(locationManager.locate(anyString())).willReturn(fail);

		SoptMapLocationBackfillResult result = service.backfill(10L, 2);

		assertThat(result.nextCursor()).isEqualTo(12L);
		assertThat(result.failedIds()).containsExactly(11L, 12L);
	}

	@Test
	@DisplayName("인터럽트되면 남은 대상을 처리하지 않고 멈춘다")
	void interrupted() {
		AtomicInteger pauses = new AtomicInteger();
		SoptMapLocationBackfillService interruptible = new SoptMapLocationBackfillService(soptMapService,
			locationManager) {
			@Override
			boolean pause() {
				return pauses.incrementAndGet() < 2; // 두 번째 대기에서 인터럽트
			}
		};
		given(soptMapService.findLocationBackfillTargets(null, 50)).willReturn(List.of(
			new SoptMapLocationTarget(1L, "주소1"),
			new SoptMapLocationTarget(2L, "주소2"),
			new SoptMapLocationTarget(3L, "주소3")));
		given(locationManager.locate(anyString())).willReturn(ok);
		given(soptMapService.applyBackfilledLocation(anyLong(), anyString(), any())).willReturn(true);

		SoptMapLocationBackfillResult result = interruptible.backfill(null, 50);

		assertThat(result.interrupted()).isTrue();
		assertThat(result.succeeded()).isEqualTo(2);
		assertThat(result.nextCursor()).isEqualTo(2L);
		then(locationManager).should(never()).locate("주소3");
	}

	@Test
	@DisplayName("한 번에 처리하는 개수는 최대 200건으로 제한한다")
	void limit() {
		given(soptMapService.findLocationBackfillTargets(any(), anyInt())).willReturn(List.of());

		service.backfill(null, 10_000);

		then(soptMapService).should().findLocationBackfillTargets(null, SoptMapLocationBackfillService.MAX_LIMIT);
	}
}
