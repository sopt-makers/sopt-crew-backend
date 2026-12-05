package org.sopt.makers.crew.main.external.kakao;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.sopt.makers.crew.main.external.kakao.dto.KakaoAddressSearchResponse;
import org.sopt.makers.crew.main.external.kakao.dto.KakaoAddressSearchResponse.Document;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * [임시] 카카오 fallback 제거 시 함께 삭제
 */
class KakaoAddressSearchResponseParsingTest {

	@Test
	@DisplayName("실제 카카오 주소 검색 응답을 파싱한다")
	void parse() throws Exception {
		// 2026-12-05 실제 호출 응답 (일부 필드 생략)
		String body = """
			{"documents":[{"address":{"address_name":"서울 마포구 서교동 352-3"},
			"address_name":"서울 마포구 동교로 156-12","address_type":"ROAD_ADDR",
			"road_address":{"address_name":"서울 마포구 동교로 156-12","building_name":"코이멕스빌딩"},
			"x":"126.919770198707","y":"37.5551017740435"}],
			"meta":{"is_end":true,"pageable_count":1,"total_count":1}}
			""";

		KakaoAddressSearchResponse response = new ObjectMapper().readValue(body, KakaoAddressSearchResponse.class);

		Document document = response.documents().get(0);
		assertThat(document.x()).isEqualTo("126.919770198707");
		assertThat(document.y()).isEqualTo("37.5551017740435");
		assertThat(document.bestAddressName()).isEqualTo("서울 마포구 동교로 156-12");
	}
}
