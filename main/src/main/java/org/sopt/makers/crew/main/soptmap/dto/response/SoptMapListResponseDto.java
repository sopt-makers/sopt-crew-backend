package org.sopt.makers.crew.main.soptmap.dto.response;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.*;

import java.math.BigDecimal;
import java.util.List;

import org.sopt.makers.crew.main.entity.soptmap.MapTag;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 모든 필드는 응답에 항상 포함된다(required). 값이 없을 수 있는 필드는 null로 내려간다(nullable).
 */
@Schema(name = "SoptMapListResponseDto", description = "솝맵 목록 아이템")
@Getter
@RequiredArgsConstructor
@Builder
public class SoptMapListResponseDto {

	@Schema(description = "솝맵 ID", example = "1", requiredMode = REQUIRED)
	private final Long id;

	@Schema(description = "장소 이름", example = "온더플랜", requiredMode = REQUIRED)
	private final String placeName;

	@Schema(description = "한줄 소개 (숙소는 null)", example = "장소 너무 좋아요", requiredMode = REQUIRED, nullable = true)
	private final String description;

	@Schema(description = "장소 태그", example = "[\"CAFE\"]", requiredMode = REQUIRED)
	private final List<MapTag> mapTags;

	@Schema(description = "주변 지하철역 이름 (없으면 빈 배열)", example = "[\"강남역\", \"건대입구역\"]", requiredMode = REQUIRED)
	private final List<String> subwayStationNames;

	@Schema(description = "추천 수", example = "5", requiredMode = REQUIRED)
	private final Long recommendCount;

	@Schema(description = "현재 유저의 추천 여부", example = "true", requiredMode = REQUIRED)
	private final Boolean isRecommended;

	@Schema(description = "kakao 맵 링크", example = "https://place.map.kakao.com/123", requiredMode = REQUIRED,
		nullable = true)
	private final String kakaoLink;

	@Schema(description = "naver 맵 링크 (기존 데이터)", example = "https://naver.me/xxxx", requiredMode = REQUIRED,
		nullable = true)
	private final String naverLink;

	@Schema(description = "장소 등록한 사람의 이름 (탈퇴 등으로 조회되지 않으면 null)", example = "김효준", requiredMode = REQUIRED,
		nullable = true)
	private final String creatorName;

	@Schema(description = "내가 등록했는지", example = "false", requiredMode = REQUIRED)
	private final Boolean isCreator;

	@Schema(description = "좋았어요 (숙소 외 null)", example = "가격이 저렴하고 인프라가 좋아요", requiredMode = REQUIRED,
		nullable = true)
	private final String goodPoint;

	@Schema(description = "아쉬웠어요 (숙소 외 null)", example = "2층 층고가 낮아요", requiredMode = REQUIRED, nullable = true)
	private final String badPoint;

	@Schema(description = "실제 숙박 인원 (숙소 외 또는 미입력 시 null)", example = "13", requiredMode = REQUIRED, nullable = true)
	private final Integer capacity;

	@Schema(description = "숙박비 총액 (숙소 외 또는 미입력 시 null)", example = "4600000", requiredMode = REQUIRED, nullable = true)
	private final Long totalPrice;

	@Schema(description = "숙박 일수 (숙소 외 또는 미입력 시 null)", example = "13", requiredMode = REQUIRED, nullable = true)
	private final Integer nights;

	@Schema(description = "예약 사이트 링크 (숙소 외 null)", example = "https://www.airbnb.co.kr/rooms/123", requiredMode = REQUIRED,
		nullable = true)
	private final String reservationLink;

	@Schema(description = "도로명주소 (기존 데이터는 null)", example = "서울특별시 마포구 동교로 156-12", requiredMode = REQUIRED,
		nullable = true)
	private final String roadAddress;

	@Schema(description = "상세주소", example = "3층", requiredMode = REQUIRED, nullable = true)
	private final String detailAddress;

	@Schema(description = "장소 검색에서 선택한 장소명", example = "홍대 파티룸 포텐하우스", requiredMode = REQUIRED, nullable = true)
	private final String kakaoPlaceName;

	@Schema(description = "위도 (좌표 없으면 null)", example = "37.5571", requiredMode = REQUIRED, nullable = true)
	private final BigDecimal latitude;

	@Schema(description = "경도 (좌표 없으면 null)", example = "126.9245", requiredMode = REQUIRED, nullable = true)
	private final BigDecimal longitude;
}
