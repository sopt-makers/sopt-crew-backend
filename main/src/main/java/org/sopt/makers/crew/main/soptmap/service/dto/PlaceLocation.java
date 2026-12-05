package org.sopt.makers.crew.main.soptmap.service.dto;

import java.math.BigDecimal;

/**
 * 주소 정규화 + 좌표(WGS84) 결과
 * - roadAddress: 도로명주소 API로 정규화한 주소. 정규화에 실패하면 입력 주소 그대로
 * - latitude/longitude: 좌표 변환에 실패하면 null
 */
public record PlaceLocation(String roadAddress, BigDecimal latitude, BigDecimal longitude) {

	public static PlaceLocation addressOnly(String roadAddress) {
		return new PlaceLocation(roadAddress, null, null);
	}

	public boolean hasCoordinate() {
		return latitude != null && longitude != null;
	}
}
