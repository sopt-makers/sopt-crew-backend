package org.sopt.makers.crew.main.soptmap.service;

import java.util.List;

import org.sopt.makers.crew.main.soptmap.service.dto.PlaceLocation;
import org.sopt.makers.crew.main.soptmap.service.dto.SoptMapLocation;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

/**
 * 도로명주소로 솝맵 위치(정규화 주소, 좌표, 주변 지하철역)를 산출한다.
 * 외부 API를 호출하므로 트랜잭션 밖에서 호출해야 한다. (DB 커넥션 점유 방지)
 */
@Component
@RequiredArgsConstructor
public class SoptMapLocationManager {

	private final PlaceLocationResolver placeLocationResolver;
	private final NearbyStationFinder nearbyStationFinder;

	public SoptMapLocation locate(String roadAddress) {
		PlaceLocation location = placeLocationResolver.resolve(roadAddress);
		if (!location.hasCoordinate()) {
			return new SoptMapLocation(location.roadAddress(), null, null, List.of());
		}
		List<Long> nearbyStationIds = nearbyStationFinder.findNearbyStationIds(location.latitude(),
			location.longitude());
		return new SoptMapLocation(location.roadAddress(), location.latitude(), location.longitude(),
			nearbyStationIds);
	}
}
