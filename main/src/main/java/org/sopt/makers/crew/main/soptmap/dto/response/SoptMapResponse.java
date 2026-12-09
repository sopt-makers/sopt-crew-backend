package org.sopt.makers.crew.main.soptmap.dto.response;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.*;

import java.util.List;

import org.sopt.makers.crew.main.soptmap.dto.CreateSoptMapResponseDto;
import org.sopt.makers.crew.main.soptmap.dto.ToggleSoptMapRecommendDto;
import org.sopt.makers.crew.main.soptmap.service.dto.SubwayStationDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SoptMapResponse {

	@Schema(name = "CreateSoptMapResponse", description = "솝맵 등록/수정 응답")
	@Getter
	@RequiredArgsConstructor
	public static class CreateSoptMapResponse {
		@Schema(description = "솝맵 ID", example = "1", requiredMode = REQUIRED)
		private final Long id;

		@Schema(description = "유저의 첫 솝맵 등록 여부 (수정 시에는 항상 false)", example = "true", requiredMode = REQUIRED)
		private final Boolean firstRegistered;

		public static CreateSoptMapResponse from(Long id) {
			return new CreateSoptMapResponse(id, false);
		}

		public static CreateSoptMapResponse from(CreateSoptMapResponseDto dto) {
			return new CreateSoptMapResponse(dto.soptMapId(), dto.firstRegistered());
		}
	}

	@Getter
	@RequiredArgsConstructor
	public static class SearchSubwayStationResponse {
		private final List<SubwayStationDto> stations;

		public static SearchSubwayStationResponse from(List<SubwayStationDto> subwayStationDtos) {
			return new SearchSubwayStationResponse(subwayStationDtos);
		}
	}

	@Getter
	@RequiredArgsConstructor
	public static class ToggleSoptMapResponse {
		private final Long soptMapId;
		private final Boolean toggleStatus;

		public static ToggleSoptMapResponse from(ToggleSoptMapRecommendDto toggleSoptMapRecommendDto) {
			return new ToggleSoptMapResponse(toggleSoptMapRecommendDto.soptMapId(),
				toggleSoptMapRecommendDto.isRecommended());
		}
	}

	@Getter
	@RequiredArgsConstructor
	public static class SoptMapEventResponse {
		private final Boolean isWinLottery;

		public static SoptMapEventResponse from(Boolean isWinLottery) {
			return new SoptMapEventResponse(isWinLottery);
		}
	}

	@Getter
	@RequiredArgsConstructor
	public static class SoptMapGiftResponse {
		private final Long giftId;
		private final String giftUrl;

		public static SoptMapGiftResponse from(Long giftId, String giftUrl) {
			return new SoptMapGiftResponse(giftId, giftUrl);
		}
	}

}
