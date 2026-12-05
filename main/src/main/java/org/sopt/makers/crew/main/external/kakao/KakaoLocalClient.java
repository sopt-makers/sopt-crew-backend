package org.sopt.makers.crew.main.external.kakao;

import java.util.Optional;

import org.sopt.makers.crew.main.external.kakao.config.KakaoLocalProperties;
import org.sopt.makers.crew.main.external.kakao.dto.KakaoAddressSearchResponse;
import org.sopt.makers.crew.main.external.kakao.dto.KakaoAddressSearchResponse.Document;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import lombok.RequiredArgsConstructor;

/**
 * [임시] 좌표제공 API 승인 전 dev 환경에서 지도 마커 테스트를 위한 카카오 주소 검색 fallback
 * - 카카오 로컬 API 응답의 주소/좌표는 저장 불가 정책이다.
 * - 허용 범위: dev 환경의 FE 지도 마커 테스트용 데이터에 한해, 좌표제공 API 승인 전까지만 임시로 사용한다.
 *   prod/traffic에서는 설정으로 비활성화되어 있고, dev 데이터는 prod로 이관하지 않는다.
 * TODO: 좌표제공 API 승인 후 prod 배포 전에 제거한다.
 */
@Component
@RequiredArgsConstructor
public class KakaoLocalClient {

	private static final String ADDRESS_SEARCH_PATH = "/v2/local/search/address.json";

	private final WebClient kakaoLocalWebClient;
	private final KakaoLocalProperties properties;

	public boolean isEnabled() {
		return properties.isEnabled() && properties.getRestApiKey() != null && !properties.getRestApiKey().isBlank();
	}

	public Optional<Document> searchAddress(String query) {
		KakaoAddressSearchResponse response = kakaoLocalWebClient.get()
			.uri(uriBuilder -> uriBuilder.path(ADDRESS_SEARCH_PATH)
				.queryParam("query", query)
				.queryParam("size", 1)
				.build())
			.header("Authorization", "KakaoAK " + properties.getRestApiKey())
			.retrieve()
			.bodyToMono(KakaoAddressSearchResponse.class)
			.block();

		if (response == null || response.documents() == null) {
			return Optional.empty();
		}
		return response.documents().stream().findFirst();
	}
}
