package org.sopt.makers.crew.main.soptmap.service.dto;

import java.util.List;

import org.sopt.makers.crew.main.entity.soptmap.MapTag;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Builder
public class UpdateSoptMapDto implements SoptMapContent {

	private final String placeName;
	private final String description;
	private final List<MapTag> tags;
	private final String naverLink;
	private final String kakaoLink;

	// 숙소 전용
	private final String goodPoint;
	private final String badPoint;
	private final Integer capacity;
	private final Long totalPrice;
	private final Integer nights;
	private final String reservationLink;

	// 위치
	private final String roadAddress;
	private final String detailAddress;
	private final String kakaoPlaceName;

}
