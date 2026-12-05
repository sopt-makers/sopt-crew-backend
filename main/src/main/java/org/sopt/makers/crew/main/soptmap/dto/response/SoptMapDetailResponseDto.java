package org.sopt.makers.crew.main.soptmap.dto.response;

import java.math.BigDecimal;
import java.util.List;

import org.sopt.makers.crew.main.entity.soptmap.MapTag;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Schema(name = "SoptMapDetailResponseDto", description = "솝맵 상세조회 응답 Dto")
@Getter
@RequiredArgsConstructor
@Builder
public class SoptMapDetailResponseDto {

    @Schema(description = "솝맵 ID", example = "1")
    private final Long id;

    @Schema(description = "장소 이름", example = "온더플랜")
    private final String placeName;

    @Schema(description = "한줄 소개", example = "장소 너무 좋아요")
    private final String description;

    @Schema(description = "장소 태그", example = "[\"FOOD\", \"CAFE\"]")
    private final List<MapTag> tags;

    @Schema(description = "주변 지하철역 이름", example = "[\"강남역\", \"건대입구역\"]")
    private final List<String> stationNames;

    @Schema(description = "추천 수", example = "5")
    private final Long recommendCount;

    @Schema(description = "현재 유저의 추천 여부", example = "true")
    private final Boolean isRecommended;

    @Schema(description = "kakao 맵 링크", example = "https://~~~")
    private final String kakaoLink;

    @Schema(description = "naver 맵 링크", example = "https://~~~")
    private final String naverLink;

    @Schema(description = "장소 등록한 사람의 이름", example = "김효준")
    private final String creatorName;

    @Schema(description = "내가 등록했는지", example = "false")
    private final Boolean isCreator;

    @Schema(description = "좋았어요 (숙소)", example = "가격이 저렴하고 인프라가 좋아요")
    private final String goodPoint;

    @Schema(description = "아쉬웠어요 (숙소)", example = "2층 층고가 낮아요")
    private final String badPoint;

    @Schema(description = "실제 숙박 인원 (숙소)", example = "13")
    private final Integer capacity;

    @Schema(description = "숙박비 총액 (숙소)", example = "4600000")
    private final Long totalPrice;

    @Schema(description = "숙박 일수 (숙소)", example = "13")
    private final Integer nights;

    @Schema(description = "예약 사이트 링크 (숙소)", example = "https://www.airbnb.co.kr/rooms/123")
    private final String reservationLink;

    @Schema(description = "도로명주소", example = "서울 마포구 동교로 156-12")
    private final String roadAddress;

    @Schema(description = "상세주소", example = "3층")
    private final String detailAddress;

    @Schema(description = "장소 검색에서 선택한 장소명", example = "홍대 파티룸 포텐하우스")
    private final String kakaoPlaceName;

    @Schema(description = "위도 (좌표 없으면 null)", example = "37.5571")
    private final BigDecimal latitude;

    @Schema(description = "경도 (좌표 없으면 null)", example = "126.9245")
    private final BigDecimal longitude;
}
