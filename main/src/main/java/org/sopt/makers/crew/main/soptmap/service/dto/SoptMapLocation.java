package org.sopt.makers.crew.main.soptmap.service.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 솝맵에 반영할 위치 정보 (정규화된 도로명주소, 좌표, 주변 지하철역)
 */
public record SoptMapLocation(String roadAddress, BigDecimal latitude, BigDecimal longitude,
							  List<Long> nearbyStationIds) {

	public boolean hasCoordinate() {
		return latitude != null && longitude != null;
	}
}
