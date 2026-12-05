package org.sopt.makers.crew.main.external.kakao.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * [임시] 카카오 로컬 주소 검색 응답 (/v2/local/search/address.json)
 * TODO: 좌표제공 API 승인 후 prod 배포 전에 제거한다.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record KakaoAddressSearchResponse(List<Document> documents) {

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Document(
		@JsonProperty("address_name") String addressName,
		String x, // 경도
		String y, // 위도
		@JsonProperty("road_address") RoadAddress roadAddress) {

		public String bestAddressName() {
			if (roadAddress != null && roadAddress.addressName() != null && !roadAddress.addressName().isBlank()) {
				return roadAddress.addressName();
			}
			return addressName;
		}
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record RoadAddress(@JsonProperty("address_name") String addressName) {
	}
}
