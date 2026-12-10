package org.sopt.makers.crew.main.global.util;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.sopt.makers.crew.main.global.util.CoordinateConverter.LatLng;

class CoordinateConverterTest {

	@Test
	@DisplayName("UTM-K 원점(1000000, 2000000)은 위도 38, 경도 127.5로 변환된다")
	void origin() {
		LatLng latLng = CoordinateConverter.utmkToWgs84(1_000_000, 2_000_000);

		assertThat(latLng.latitude().doubleValue()).isCloseTo(38.0, within(1e-6));
		assertThat(latLng.longitude().doubleValue()).isCloseTo(127.5, within(1e-6));
	}

	@Test
	@DisplayName("서울 지역 UTM-K 좌표는 서울 위경도 범위로 변환된다")
	void seoul() {
		LatLng latLng = CoordinateConverter.utmkToWgs84(953_000, 1_952_000);

		assertThat(latLng.latitude().doubleValue()).isBetween(37.4, 37.7);
		assertThat(latLng.longitude().doubleValue()).isBetween(126.8, 127.2);
		assertThat(latLng.latitude().scale()).isEqualTo(7);
	}

	@Test
	@DisplayName("EPSG:5179(UTM-K) 좌표가 같은 지점의 WGS84 좌표로 변환된다 (서울 마포구 동교로 156-12)")
	void knownPoint() {
		// 카카오 로컬 API 좌표(37.5551017740435, 126.919770198707)를 pyproj로 EPSG:5179 변환한 값
		LatLng latLng = CoordinateConverter.utmkToWgs84(948_750.9, 1_950_797.7);

		assertThat(latLng.latitude().doubleValue()).isCloseTo(37.5551018, within(1e-5));
		assertThat(latLng.longitude().doubleValue()).isCloseTo(126.9197702, within(1e-5));
	}
}
