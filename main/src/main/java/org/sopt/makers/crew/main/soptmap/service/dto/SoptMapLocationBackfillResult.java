package org.sopt.makers.crew.main.soptmap.service.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "SoptMapLocationBackfillResult", description = "솝맵 좌표 보완 결과")
public record SoptMapLocationBackfillResult(
	@Schema(description = "이번에 처리한 대상 수") int targets,
	@Schema(description = "좌표를 채운 수") int succeeded,
	@Schema(description = "좌표를 얻지 못한 솝맵 ID") List<Long> failedIds) {
}
