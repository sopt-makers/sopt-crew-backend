package org.sopt.makers.crew.main.entity.soptmap;

import static org.assertj.core.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.sopt.makers.crew.main.soptmap.service.dto.CreateSoptMapDto;
import org.sopt.makers.crew.main.soptmap.service.dto.UpdateSoptMapDto;

class SoptMapTest {

	private CreateSoptMapDto accommodationDto() {
		return CreateSoptMapDto.builder()
			.placeName("마포구 아파트먼트")
			.tags(List.of(MapTag.ACCOMMODATION))
			.description("숙소에는 저장되지 않아야 함")
			.goodPoint("가격이 저렴해요")
			.badPoint("층고가 낮아요")
			.capacity(13)
			.totalPrice(4600000L)
			.nights(13)
			.reservationLink("https://www.airbnb.co.kr/rooms/1")
			.roadAddress("서울 마포구 동교로 156-12")
			.detailAddress("3층")
			.build();
	}

	@Test
	@DisplayName("숙소로 등록하면 한줄 소개는 저장하지 않는다")
	void createAccommodation() {
		SoptMap soptMap = SoptMap.create(1, accommodationDto());

		assertThat(soptMap.isAccommodation()).isTrue();
		assertThat(soptMap.getDescription()).isNull();
		assertThat(soptMap.getGoodPoint()).isEqualTo("가격이 저렴해요");
		assertThat(soptMap.getTotalPrice()).isEqualTo(4600000L);
		assertThat(soptMap.getDetailAddress()).isEqualTo("3층");
	}

	@Test
	@DisplayName("숙소에서 다른 카테고리로 바꾸면 숙소 전용 값을 삭제한다")
	void changeFromAccommodation() {
		SoptMap soptMap = SoptMap.create(1, accommodationDto());

		soptMap.update(UpdateSoptMapDto.builder()
			.placeName("마포구 카페")
			.tags(List.of(MapTag.CAFE))
			.description("커피가 맛있어요")
			.goodPoint("남아있으면 안 됨")
			.reservationLink("https://a.com")
			.build());

		assertThat(soptMap.isAccommodation()).isFalse();
		assertThat(soptMap.getDescription()).isEqualTo("커피가 맛있어요");
		assertThat(soptMap.getGoodPoint()).isNull();
		assertThat(soptMap.getBadPoint()).isNull();
		assertThat(soptMap.getCapacity()).isNull();
		assertThat(soptMap.getTotalPrice()).isNull();
		assertThat(soptMap.getNights()).isNull();
		assertThat(soptMap.getReservationLink()).isNull();
	}

	@Test
	@DisplayName("같은 도로명주소인지 비교한다")
	void sameRoadAddress() {
		SoptMap soptMap = SoptMap.create(1, accommodationDto());
		soptMap.updateLocation("서울 마포구 동교로 156-12", null, null, List.of());

		assertThat(soptMap.isSameRoadAddress("서울 마포구 동교로 156-12")).isTrue();
		assertThat(soptMap.isSameRoadAddress("서울 마포구 동교로 1")).isFalse();
	}

	@Test
	@DisplayName("좌표 변환에 실패하면 좌표와 주변 역을 비운다")
	void updateLocationFailed() {
		SoptMap soptMap = SoptMap.create(1, accommodationDto());
		soptMap.updateLocation("주소", new java.math.BigDecimal("37.5"), new java.math.BigDecimal("126.9"), List.of(1L));

		soptMap.updateLocation("주소", null, null, List.of());

		assertThat(soptMap.hasCoordinate()).isFalse();
		assertThat(soptMap.getNearbyStationIds()).isEmpty();
	}
}
