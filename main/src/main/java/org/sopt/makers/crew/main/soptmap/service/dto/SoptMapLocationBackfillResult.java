package org.sopt.makers.crew.main.soptmap.service.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "SoptMapLocationBackfillResult", description = "솝맵 좌표 보완 결과")
public record SoptMapLocationBackfillResult(
	@Schema(description = "이번에 처리한 대상 수") int targets,
	@Schema(description = "좌표를 채운 수") int succeeded,
	@Schema(description = "좌표를 얻지 못했거나 주소가 바뀌어 건너뛴 솝맵 ID") List<Long> failedIds,
	@Schema(description = "다음 호출에 afterId로 넘길 값 (null이면 남은 대상 없음)") Long nextCursor,
	@Schema(description = "중간에 중단되었는지 여부") boolean interrupted) {
}
