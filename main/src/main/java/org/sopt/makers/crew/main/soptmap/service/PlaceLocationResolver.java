package org.sopt.makers.crew.main.soptmap.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import java.util.function.Supplier;

import org.sopt.makers.crew.main.external.juso.JusoClient;
import org.sopt.makers.crew.main.external.juso.dto.JusoAddress;
import org.sopt.makers.crew.main.external.juso.dto.JusoCoordinate;
import org.sopt.makers.crew.main.external.kakao.KakaoLocalClient;
import org.sopt.makers.crew.main.external.kakao.dto.KakaoAddressSearchResponse.Document;
import org.sopt.makers.crew.main.global.util.CoordinateConverter;
import org.sopt.makers.crew.main.global.util.CoordinateConverter.LatLng;
import org.sopt.makers.crew.main.soptmap.service.dto.PlaceLocation;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 도로명주소 → 정규화된 주소 + 좌표
 * 1. 도로명주소 검색 API로 공식 도로명주소와 주소 키를 얻는다.
 * 2. 좌표제공 API로 좌표(UTM-K)를 조회해 WGS84로 변환한다.
 * 3. [임시] 좌표를 얻지 못했고 카카오 fallback이 켜져 있으면 카카오 주소 검색으로 좌표(와 주소)를 채운다.
 * 어느 단계가 실패해도 예외를 던지지 않는다. (기능명세 2-09 ⑥: 좌표 변환 실패 시에도 등록은 완료)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PlaceLocationResolver {

	private static final int SCALE = 7;

	private final JusoClient jusoClient;
	private final KakaoLocalClient kakaoLocalClient;

	public PlaceLocation resolve(String rawAddress) {
		if (rawAddress == null || rawAddress.isBlank()) {
			return PlaceLocation.addressOnly(rawAddress);
		}

		Optional<JusoAddress> jusoAddress = safely("juso-search", () -> jusoClient.searchAddress(rawAddress));
		String roadAddress = jusoAddress.map(JusoAddress::normalizedAddress).orElse(rawAddress);

		Optional<LatLng> coordinate = jusoAddress
			.flatMap(address -> safely("juso-coord", () -> jusoClient.findCoordinate(address)))
			.flatMap(this::toLatLng);
		if (coordinate.isPresent()) {
			return new PlaceLocation(roadAddress, coordinate.get().latitude(), coordinate.get().longitude());
		}

		// TODO: [임시] 좌표제공 API 승인 후 prod 배포 전에 아래 카카오 fallback을 제거한다.
		if (kakaoLocalClient.isEnabled()) {
			Optional<Document> kakao = safely("kakao-address", () -> kakaoLocalClient.searchAddress(roadAddress));
			Optional<PlaceLocation> fromKakao = kakao.flatMap(document -> toPlaceLocation(document,
				jusoAddress.isPresent() ? roadAddress : document.bestAddressName()));
			if (fromKakao.isPresent()) {
				return fromKakao.get();
			}
		}

		log.warn("[place-location] coordinate not resolved: {}", rawAddress);
		return PlaceLocation.addressOnly(roadAddress);
	}

	private Optional<LatLng> toLatLng(JusoCoordinate coordinate) {
		try {
			return Optional.of(CoordinateConverter.utmkToWgs84(
				Double.parseDouble(coordinate.entX()), Double.parseDouble(coordinate.entY())));
		} catch (RuntimeException e) {
			log.warn("[place-location] invalid juso coordinate: {}", coordinate);
			return Optional.empty();
		}
	}

	private Optional<PlaceLocation> toPlaceLocation(Document document, String roadAddress) {
		try {
			BigDecimal latitude = new BigDecimal(document.y()).setScale(SCALE, RoundingMode.HALF_UP);
			BigDecimal longitude = new BigDecimal(document.x()).setScale(SCALE, RoundingMode.HALF_UP);
			String address = roadAddress == null || roadAddress.isBlank() ? document.addressName() : roadAddress;
			return Optional.of(new PlaceLocation(address, latitude, longitude));
		} catch (RuntimeException e) {
			log.warn("[place-location] invalid kakao coordinate: {}", document);
			return Optional.empty();
		}
	}

	private <T> Optional<T> safely(String step, Supplier<Optional<T>> call) {
		try {
			return call.get();
		} catch (RuntimeException e) {
			log.warn("[place-location] {} failed: {}", step, e.getMessage());
			return Optional.empty();
		}
	}
}
