package org.sopt.makers.crew.main.admin.v2;

import org.sopt.makers.crew.main.soptmap.service.SoptMapLocationBackfillService;
import org.sopt.makers.crew.main.soptmap.service.dto.SoptMapLocationBackfillResult;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

/**
 * 솝맵 운영용 API (어드민 키 경로로 보호)
 */
@RestController
@RequestMapping("/admin/v2/${custom.paths.adminKey}/soptmap")
@RequiredArgsConstructor
public class AdminSoptMapController {

	private final SoptMapLocationBackfillService soptMapLocationBackfillService;

	/**
	 * 도로명주소는 있지만 좌표가 없는 장소의 좌표/주변 지하철역을 다시 산출한다.
	 * 한 번에 최대 200건, 건당 약 0.6초. 남은 대상이 있으면 다시 호출한다.
	 */
	@PostMapping("/locations/backfill")
	public ResponseEntity<SoptMapLocationBackfillResult> backfillLocations(
		@RequestParam(defaultValue = "50") int limit) {
		return ResponseEntity.ok(soptMapLocationBackfillService.backfill(limit));
	}
}
