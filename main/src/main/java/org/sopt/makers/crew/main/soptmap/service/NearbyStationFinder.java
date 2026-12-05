package org.sopt.makers.crew.main.soptmap.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

import org.sopt.makers.crew.main.entity.soptmap.SubwayStation;
import org.sopt.makers.crew.main.entity.soptmap.repository.SubwayStationRepository;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

/**
 * 좌표 기준으로 가까운 지하철역을 찾는다. (기능명세 2-09 ⑤)
 * - 반경 MAX_DISTANCE_METERS 이내의 역 중 가까운 순으로 최대 MAX_COUNT개
 * - 반경 안에 역이 없으면 빈 목록 (예: 지하철이 없는 지역의 숙소)
 * - 직선거리 기준이다.
 */
@Component
@RequiredArgsConstructor
public class NearbyStationFinder {

	static final double MAX_DISTANCE_METERS = 1_000;
	static final int MAX_COUNT = 2;

	private static final double EARTH_RADIUS_METERS = 6_371_000;
	private static final double METERS_PER_LATITUDE_DEGREE = 111_320;
	private static final int SCALE = 7;

	private final SubwayStationRepository subwayStationRepository;

	public List<Long> findNearbyStationIds(BigDecimal latitude, BigDecimal longitude) {
		if (latitude == null || longitude == null) {
			return List.of();
		}
		double lat = latitude.doubleValue();
		double lng = longitude.doubleValue();

		// 1차: 반경을 감싸는 사각형으로 후보를 좁힌다.
		double latDelta = MAX_DISTANCE_METERS / METERS_PER_LATITUDE_DEGREE;
		double lngDelta = MAX_DISTANCE_METERS / (METERS_PER_LATITUDE_DEGREE * Math.cos(Math.toRadians(lat)));
		List<SubwayStation> candidates = subwayStationRepository.findAllByLatitudeBetweenAndLongitudeBetween(
			toDecimal(lat - latDelta), toDecimal(lat + latDelta),
			toDecimal(lng - lngDelta), toDecimal(lng + lngDelta));

		// 2차: 실제 거리로 거르고 가까운 순으로 정렬한다.
		return candidates.stream()
			.map(station -> new StationDistance(station.getId(),
				distanceMeters(lat, lng, station.getLatitude().doubleValue(), station.getLongitude().doubleValue())))
			.filter(sd -> sd.distance() <= MAX_DISTANCE_METERS)
			.sorted(Comparator.comparingDouble(StationDistance::distance))
			.limit(MAX_COUNT)
			.map(StationDistance::stationId)
			.toList();
	}

	static double distanceMeters(double lat1, double lng1, double lat2, double lng2) {
		double dLat = Math.toRadians(lat2 - lat1);
		double dLng = Math.toRadians(lng2 - lng1);
		double a = Math.pow(Math.sin(dLat / 2), 2)
			+ Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.pow(Math.sin(dLng / 2), 2);
		return 2 * EARTH_RADIUS_METERS * Math.asin(Math.sqrt(a));
	}

	private BigDecimal toDecimal(double value) {
		return BigDecimal.valueOf(value).setScale(SCALE, RoundingMode.HALF_UP);
	}

	private record StationDistance(Long stationId, double distance) {
	}
}
