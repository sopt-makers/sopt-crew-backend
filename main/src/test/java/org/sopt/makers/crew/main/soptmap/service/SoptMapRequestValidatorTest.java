package org.sopt.makers.crew.main.soptmap.service;

import static org.assertj.core.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.sopt.makers.crew.main.entity.soptmap.MapTag;
import org.sopt.makers.crew.main.global.exception.BadRequestException;
import org.sopt.makers.crew.main.global.exception.ErrorStatus;
import org.sopt.makers.crew.main.soptmap.dto.request.SoptMapRequest.CreateSoptMapRequest;

class SoptMapRequestValidatorTest {

	private final SoptMapRequestValidator validator = new SoptMapRequestValidator();

	private CreateSoptMapRequest request(List<MapTag> tags, String description, String goodPoint, String badPoint,
		Long totalPrice, Integer nights, String reservationLink) {
		return new CreateSoptMapRequest("장소", description, tags, null, null, null,
			goodPoint, badPoint, null, totalPrice, nights, reservationLink, "서울 강남구 강남대로 396", null);
	}

	private CreateSoptMapRequest accommodation(Long totalPrice, Integer nights, String reservationLink) {
		return request(List.of(MapTag.ACCOMMODATION), null, "좋았어요", "아쉬웠어요", totalPrice, nights, reservationLink);
	}

	private void assertError(CreateSoptMapRequest request, ErrorStatus status) {
		assertThatThrownBy(() -> validator.validate(request))
			.isInstanceOf(BadRequestException.class)
			.hasMessageContaining(status.getErrorCode());
	}

	@Nested
	class 공통 {

		@Test
		@DisplayName("태그는 정확히 1개여야 한다")
		void tagCount() {
			assertError(request(List.of(MapTag.FOOD, MapTag.CAFE), "소개", null, null, null, null, null),
				ErrorStatus.INVALID_SOPT_MAP_TAG_COUNT);
			assertError(request(List.of(), "소개", null, null, null, null, null),
				ErrorStatus.INVALID_SOPT_MAP_TAG_COUNT);
		}

		@Test
		@DisplayName("태그에 null이 들어 있으면 실패한다")
		void nullTag() {
			assertError(request(java.util.Collections.singletonList(null), "소개", null, null, null, null, null),
				ErrorStatus.INVALID_SOPT_MAP_TAG_COUNT);
		}
	}

	@Nested
	class 숙소_외 {

		@Test
		@DisplayName("한줄 소개가 있으면 통과한다")
		void valid() {
			assertThatCode(() -> validator.validate(
				request(List.of(MapTag.CAFE), "소개", null, null, null, null, null)))
				.doesNotThrowAnyException();
		}

		@Test
		@DisplayName("한줄 소개가 없으면 실패한다")
		void missingDescription() {
			assertError(request(List.of(MapTag.CAFE), " ", null, null, null, null, null),
				ErrorStatus.MISSING_SOPT_MAP_DESCRIPTION);
		}
	}

	@Nested
	class 숙소 {

		@Test
		@DisplayName("필수값만 있으면 통과한다 (한줄 소개 불필요)")
		void validWithoutOptional() {
			assertThatCode(() -> validator.validate(accommodation(null, null, "https://www.airbnb.co.kr/rooms/1")))
				.doesNotThrowAnyException();
		}

		@Test
		@DisplayName("가격과 숙박 일수를 함께 입력하면 통과한다")
		void validWithPrice() {
			assertThatCode(() -> validator.validate(accommodation(4600000L, 13, "https://agoda.com/x?a=1")))
				.doesNotThrowAnyException();
		}

		@Test
		@DisplayName("좋았어요/아쉬웠어요가 없으면 실패한다")
		void missingReview() {
			assertError(request(List.of(MapTag.ACCOMMODATION), null, "좋았어요", null, null, null, "https://a.com"),
				ErrorStatus.MISSING_SOPT_MAP_ACCOMMODATION_REVIEW);
		}

		@Test
		@DisplayName("예약 링크가 없으면 실패한다")
		void missingReservationLink() {
			assertError(accommodation(null, null, null), ErrorStatus.MISSING_SOPT_MAP_RESERVATION_LINK);
		}

		@Test
		@DisplayName("예약 링크가 URL 형식이 아니면 실패한다")
		void invalidReservationLink() {
			assertError(accommodation(null, null, "airbnb"), ErrorStatus.INVALID_SOPT_MAP_LINK);
			assertError(accommodation(null, null, "ftp://a.com"), ErrorStatus.INVALID_SOPT_MAP_LINK);
			assertError(accommodation(null, null, "https://agoda.com:abc/x"), ErrorStatus.INVALID_SOPT_MAP_LINK);
			assertError(accommodation(null, null, "https://user@agoda.com/x"), ErrorStatus.INVALID_SOPT_MAP_LINK);
		}

		@Test
		@DisplayName("숫자 포트와 쿼리 문자열이 있는 예약 링크는 통과한다")
		void validReservationLinkWithPort() {
			assertThatCode(() -> validator.validate(accommodation(null, null, "https://agoda.com:8443/x?a=1&b=가")))
				.doesNotThrowAnyException();
		}

		@Test
		@DisplayName("가격과 숙박 일수 중 하나만 입력하면 실패한다")
		void pricePair() {
			assertError(accommodation(100000L, null, "https://a.com"), ErrorStatus.INVALID_SOPT_MAP_PRICE_PAIR);
			assertError(accommodation(null, 2, "https://a.com"), ErrorStatus.INVALID_SOPT_MAP_PRICE_PAIR);
		}
	}
}
