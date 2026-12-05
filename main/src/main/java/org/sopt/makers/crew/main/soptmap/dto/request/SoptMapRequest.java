package org.sopt.makers.crew.main.soptmap.dto.request;

import java.util.List;

import org.sopt.makers.crew.main.entity.soptmap.MapTag;
import org.sopt.makers.crew.main.soptmap.service.dto.CreateSoptMapDto;
import org.sopt.makers.crew.main.soptmap.service.dto.UpdateSoptMapDto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SoptMapRequest {
	public interface Validatable {
		List<MapTag> getTags();

		String getDescription();

		String getGoodPoint();

		String getBadPoint();

		Long getTotalPrice();

		Integer getNights();

		String getReservationLink();
	}

	@Getter
	@RequiredArgsConstructor
	public static class CreateSoptMapRequest implements Validatable {

		@Schema(description = "장소 이름", example = "온더플랜")
		@NotBlank
		@Size(max = 30)
		private final String placeName;
		@Schema(description = "한줄 소개 (숙소 외 카테고리 필수)", example = "장소 너무 좋아요")
		@Size(max = 80)
		private final String description;
		@Schema(description = "장소 태그 (1개)", example = "[\"ACCOMMODATION\"]")
		@NotNull
		private final List<MapTag> tags;
		@Schema(description = "네이버 지도 링크 (기존 데이터 호환용, 신규 등록 시 미사용)", example = "https://naver.me/xxxx")
		private final String naverLink;
		@Schema(description = "카카오맵 링크. 장소 검색(카카오 키워드 검색) 결과에서 선택한 장소의 place_url을 그대로 전달. "
			+ "카드의 [장소 바로가기] 버튼에 사용되며, 없으면 버튼이 노출되지 않음", example = "https://place.map.kakao.com/1371246432")
		@Size(max = 500)
		private final String kakaoLink;
		@Schema(description = "장소 검색 결과에서 선택한 장소명 (카카오 키워드 검색 결과의 place_name). 수정 화면에서 선택한 장소 복원용",
			example = "홍대 파티룸 포텐하우스")
		@Size(max = 100)
		private final String kakaoPlaceName;

		@Schema(description = "좋았어요 (숙소 필수)", example = "가격이 저렴하고 인프라가 좋아요")
		@Size(max = 80)
		private final String goodPoint;
		@Schema(description = "아쉬웠어요 (숙소 필수)", example = "2층 층고가 낮아요")
		@Size(max = 80)
		private final String badPoint;
		@Schema(description = "실제 숙박 인원 (숙소 선택)", example = "13")
		@Min(1)
		private final Integer capacity;
		@Schema(description = "숙박비 총액 (숙소 선택, 숙박 일수와 함께 입력)", example = "4600000")
		@PositiveOrZero
		private final Long totalPrice;
		@Schema(description = "숙박 일수 (숙소 선택, 숙박비 총액과 함께 입력)", example = "13")
		@Min(1)
		private final Integer nights;
		@Schema(description = "예약 사이트 링크 (숙소 필수)", example = "https://www.airbnb.co.kr/rooms/123")
		@Size(max = 1000)
		private final String reservationLink;

		@Schema(description = "장소 검색 결과에서 선택한 장소의 도로명주소 (카카오 키워드 검색 결과의 road_address_name). "
			+ "서버가 도로명주소 API로 정규화한 주소, 좌표, 주변 지하철역을 산출해 저장함. "
			+ "수정 시 주소를 바꾸지 않았다면 조회 API로 받은 roadAddress를 그대로 전달", example = "서울 마포구 동교로 156-12")
		@NotBlank
		@Size(max = 255)
		private final String roadAddress;
		@Schema(description = "상세주소", example = "3층")
		@Size(max = 100)
		private final String detailAddress;

		public CreateSoptMapDto toDto() {
			return CreateSoptMapDto.builder()
				.placeName(placeName)
				.description(description)
				.tags(tags)
				.naverLink(naverLink)
				.kakaoLink(kakaoLink)
				.goodPoint(goodPoint)
				.badPoint(badPoint)
				.capacity(capacity)
				.totalPrice(totalPrice)
				.nights(nights)
				.reservationLink(reservationLink)
				.roadAddress(roadAddress)
				.detailAddress(detailAddress)
				.kakaoPlaceName(kakaoPlaceName)
				.build();
		}
	}

	@Getter
	@RequiredArgsConstructor
	public static class SoptMapUpdateRequest implements Validatable {

		@Schema(description = "장소 이름", example = "온더플랜")
		@NotBlank
		@Size(max = 30)
		private final String placeName;
		@Schema(description = "한줄 소개 (숙소 외 카테고리 필수)", example = "장소 너무 좋아요")
		@Size(max = 80)
		private final String description;
		@Schema(description = "장소 태그 (1개)", example = "[\"ACCOMMODATION\"]")
		@NotNull
		private final List<MapTag> tags;
		@Schema(description = "네이버 지도 링크 (기존 데이터 호환용, 신규 등록 시 미사용)", example = "https://naver.me/xxxx")
		private final String naverLink;
		@Schema(description = "카카오맵 링크. 장소 검색(카카오 키워드 검색) 결과에서 선택한 장소의 place_url을 그대로 전달. "
			+ "카드의 [장소 바로가기] 버튼에 사용되며, 없으면 버튼이 노출되지 않음", example = "https://place.map.kakao.com/1371246432")
		@Size(max = 500)
		private final String kakaoLink;
		@Schema(description = "장소 검색 결과에서 선택한 장소명 (카카오 키워드 검색 결과의 place_name). 수정 화면에서 선택한 장소 복원용",
			example = "홍대 파티룸 포텐하우스")
		@Size(max = 100)
		private final String kakaoPlaceName;

		@Schema(description = "좋았어요 (숙소 필수)", example = "가격이 저렴하고 인프라가 좋아요")
		@Size(max = 80)
		private final String goodPoint;
		@Schema(description = "아쉬웠어요 (숙소 필수)", example = "2층 층고가 낮아요")
		@Size(max = 80)
		private final String badPoint;
		@Schema(description = "실제 숙박 인원 (숙소 선택)", example = "13")
		@Min(1)
		private final Integer capacity;
		@Schema(description = "숙박비 총액 (숙소 선택, 숙박 일수와 함께 입력)", example = "4600000")
		@PositiveOrZero
		private final Long totalPrice;
		@Schema(description = "숙박 일수 (숙소 선택, 숙박비 총액과 함께 입력)", example = "13")
		@Min(1)
		private final Integer nights;
		@Schema(description = "예약 사이트 링크 (숙소 필수)", example = "https://www.airbnb.co.kr/rooms/123")
		@Size(max = 1000)
		private final String reservationLink;

		@Schema(description = "장소 검색 결과에서 선택한 장소의 도로명주소 (카카오 키워드 검색 결과의 road_address_name). "
			+ "서버가 도로명주소 API로 정규화한 주소, 좌표, 주변 지하철역을 산출해 저장함. "
			+ "수정 시 주소를 바꾸지 않았다면 조회 API로 받은 roadAddress를 그대로 전달", example = "서울 마포구 동교로 156-12")
		@NotBlank
		@Size(max = 255)
		private final String roadAddress;
		@Schema(description = "상세주소", example = "3층")
		@Size(max = 100)
		private final String detailAddress;

		public UpdateSoptMapDto toDto() {
			return UpdateSoptMapDto.builder()
				.placeName(placeName)
				.description(description)
				.tags(tags)
				.naverLink(naverLink)
				.kakaoLink(kakaoLink)
				.goodPoint(goodPoint)
				.badPoint(badPoint)
				.capacity(capacity)
				.totalPrice(totalPrice)
				.nights(nights)
				.reservationLink(reservationLink)
				.roadAddress(roadAddress)
				.detailAddress(detailAddress)
				.kakaoPlaceName(kakaoPlaceName)
				.build();
		}

	}

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public static class CheckEventWinningRequest {
		@Schema(description = "이벤트 대상 솝맵 id", example = "1")
		@NotNull
		private Long soptMapId;
	}

}
