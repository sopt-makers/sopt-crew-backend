package org.sopt.makers.crew.main.global.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.locationtech.proj4j.CRSFactory;
import org.locationtech.proj4j.CoordinateReferenceSystem;
import org.locationtech.proj4j.CoordinateTransform;
import org.locationtech.proj4j.CoordinateTransformFactory;
import org.locationtech.proj4j.ProjCoordinate;

/**
 * UTM-K(EPSG:5179, GRS80) 좌표를 WGS84 위경도로 변환한다.
 * 도로명주소 좌표제공 API가 UTM-K 좌표를 반환한다.
 */
public final class CoordinateConverter {

	private static final String UTMK_PARAMS =
		"+proj=tmerc +lat_0=38 +lon_0=127.5 +k=0.9996 +x_0=1000000 +y_0=2000000 +ellps=GRS80 +units=m +no_defs";
	private static final String WGS84_PARAMS = "+proj=longlat +datum=WGS84 +no_defs";
	private static final int SCALE = 7;

	private static final CoordinateTransform UTMK_TO_WGS84;

	static {
		CRSFactory crsFactory = new CRSFactory();
		CoordinateReferenceSystem utmk = crsFactory.createFromParameters("UTMK", UTMK_PARAMS);
		CoordinateReferenceSystem wgs84 = crsFactory.createFromParameters("WGS84", WGS84_PARAMS);
		UTMK_TO_WGS84 = new CoordinateTransformFactory().createTransform(utmk, wgs84);
	}

	private CoordinateConverter() {
	}

	public static LatLng utmkToWgs84(double x, double y) {
		ProjCoordinate result = new ProjCoordinate();
		// CoordinateTransform은 thread-safe하지 않으므로 동기화한다. (등록 시에만 호출되어 경합 거의 없음)
		synchronized (UTMK_TO_WGS84) {
			UTMK_TO_WGS84.transform(new ProjCoordinate(x, y), result);
		}
		return new LatLng(scale(result.y), scale(result.x));
	}

	private static BigDecimal scale(double value) {
		return BigDecimal.valueOf(value).setScale(SCALE, RoundingMode.HALF_UP);
	}

	public record LatLng(BigDecimal latitude, BigDecimal longitude) {
	}
}
