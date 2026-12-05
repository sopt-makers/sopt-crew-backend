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
 * - afterId 커서로 이어서 처리하므로, 계속 실패하는 장소가 뒤쪽 장소의 처리를 막지 않는다.
 *   실패한 장소는 afterId 없이 처음부터 다시 호출하면 재시도된다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SoptMapLocationBackfillService {

	static final int MAX_LIMIT = 200;
	private static final long CALL_INTERVAL_MILLIS = 600;

	private final SoptMapService soptMapService;
	private final SoptMapLocationManager soptMapLocationManager;

	/**
	 * @param afterId 이 ID 이후부터 처리한다. (이전 호출 응답의 nextCursor, 처음이면 null)
	 */
	public SoptMapLocationBackfillResult backfill(Long afterId, int limit) {
		int safeLimit = Math.max(1, Math.min(limit, MAX_LIMIT));
		List<SoptMapLocationTarget> targets = soptMapService.findLocationBackfillTargets(afterId, safeLimit);

		int succeeded = 0;
		List<Long> failedIds = new ArrayList<>();
		Long lastProcessedId = null;
		boolean interrupted = false;
		for (int i = 0; i < targets.size(); i++) {
			SoptMapLocationTarget target = targets.get(i);
			if (i > 0 && !pause()) {
				interrupted = true;
				break;
			}
			if (backfillOne(target)) {
				succeeded++;
			} else {
				failedIds.add(target.soptMapId());
			}
			lastProcessedId = target.soptMapId();
		}

		// 대상이 limit만큼 꽉 찼거나 중단됐으면 남은 대상이 있을 수 있으므로 커서를 돌려준다.
		boolean mayHaveMore = interrupted || targets.size() == safeLimit;
		Long nextCursor = mayHaveMore ? (lastProcessedId == null ? afterId : lastProcessedId) : null;

		log.info("[soptmap-backfill] targets={}, succeeded={}, failed={}, nextCursor={}, interrupted={}",
			targets.size(), succeeded, failedIds, nextCursor, interrupted);
		return new SoptMapLocationBackfillResult(targets.size(), succeeded, failedIds, nextCursor, interrupted);
	}

	private boolean backfillOne(SoptMapLocationTarget target) {
		try {
			SoptMapLocation location = soptMapLocationManager.locate(target.roadAddress());
			return soptMapService.applyBackfilledLocation(target.soptMapId(), target.roadAddress(), location);
		} catch (RuntimeException e) {
			log.warn("[soptmap-backfill] failed soptMapId={}: {}", target.soptMapId(), e.getClass().getSimpleName());
			return false;
		}
	}

	/**
	 * @return 계속 진행해도 되면 true, 인터럽트되면 false
	 */
	boolean pause() {
		try {
			Thread.sleep(CALL_INTERVAL_MILLIS);
			return true;
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			return false;
		}
	}
}
