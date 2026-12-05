package org.sopt.makers.crew.main.external.juso;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class JusoClientTest {

	@Test
	@DisplayName("검색어에서 특수문자와 SQL 예약어를 제거한다 (도로명주소 API 가이드)")
	void sanitizeKeyword() {
		assertThat(JusoClient.sanitizeKeyword("서울 마포구 동교로 156-12")).isEqualTo("서울 마포구 동교로 156-12");
		assertThat(JusoClient.sanitizeKeyword("동교로 <156> 1=1 % or select")).isEqualTo("동교로 156 1 1");
		assertThat(JusoClient.sanitizeKeyword("FORUM빌딩")).isEqualTo("FORUM빌딩");
	}
}
