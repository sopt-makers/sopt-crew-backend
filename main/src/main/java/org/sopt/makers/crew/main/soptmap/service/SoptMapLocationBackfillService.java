package org.sopt.makers.crew.main.soptmap.service;

import java.util.ArrayList;
import java.util.List;

import org.sopt.makers.crew.main.soptmap.service.dto.SoptMapLocation;
import org.sopt.makers.crew.main.soptmap.service.dto.SoptMapLocationBackfillResult;
import org.sopt.makers.crew.main.soptmap.service.dto.SoptMapLocationTarget;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 좌표 보완(backfill)
 * - 도로명주소는 있지만 좌표가 없는 장소의 위치를 다시 산출한다. (좌표제공 API 장애/승인 전 등록분)
 * - 좌표제공 API는 5초에 10건을 초과할 수 없으므로 건마다 간격을 둔다.
 * - 건별로 트랜잭션을 분리해 중간에 실패해도 앞선 결과는 유지된다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SoptMapLocationBackfillService {

	static final int MAX_LIMIT = 200;
	private static final long CALL_INTERVAL_MILLIS = 600;

	private final SoptMapService soptMapService;
	private final SoptMapLocationManager soptMapLocationManager;

	public SoptMapLocationBackfillResult backfill(int limit) {
		int safeLimit = Math.max(1, Math.min(limit, MAX_LIMIT));
		List<SoptMapLocationTarget> targets = soptMapService.findLocationBackfillTargets(safeLimit);

		int succeeded = 0;
		List<Long> failedIds = new ArrayList<>();
		for (int i = 0; i < targets.size(); i++) {
			SoptMapLocationTarget target = targets.get(i);
			if (i > 0) {
				pause();
			}
			if (backfillOne(target)) {
				succeeded++;
			} else {
				failedIds.add(target.soptMapId());
			}
		}

		log.info("[soptmap-backfill] targets={}, succeeded={}, failed={}", targets.size(), succeeded, failedIds);
		return new SoptMapLocationBackfillResult(targets.size(), succeeded, failedIds);
	}

	private boolean backfillOne(SoptMapLocationTarget target) {
		try {
			SoptMapLocation location = soptMapLocationManager.locate(target.roadAddress());
			return soptMapService.applyBackfilledLocation(target.soptMapId(), location);
		} catch (RuntimeException e) {
			log.warn("[soptmap-backfill] failed soptMapId={}: {}", target.soptMapId(), e.getMessage());
			return false;
		}
	}

	void pause() {
		try {
			Thread.sleep(CALL_INTERVAL_MILLIS);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}
}
