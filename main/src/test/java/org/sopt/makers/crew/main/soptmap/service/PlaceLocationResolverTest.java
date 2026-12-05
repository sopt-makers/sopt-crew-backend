package org.sopt.makers.crew.main.soptmap.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.sopt.makers.crew.main.external.juso.JusoClient;
import org.sopt.makers.crew.main.external.juso.dto.JusoAddress;
import org.sopt.makers.crew.main.external.juso.dto.JusoCoordinate;
import org.sopt.makers.crew.main.external.kakao.KakaoLocalClient;
import org.sopt.makers.crew.main.external.kakao.dto.KakaoAddressSearchResponse.Document;
import org.sopt.makers.crew.main.external.kakao.dto.KakaoAddressSearchResponse.RoadAddress;
import org.sopt.makers.crew.main.soptmap.service.dto.PlaceLocation;

class PlaceLocationResolverTest {

	private final JusoClient jusoClient = mock(JusoClient.class);
	private final KakaoLocalClient kakaoLocalClient = mock(KakaoLocalClient.class);
	private final PlaceLocationResolver resolver = new PlaceLocationResolver(jusoClient, kakaoLocalClient);

	private static final String RAW = "서울 마포구 동교로 156-12";
	private static final String JUSO_ADDRESS = "서울특별시 마포구 동교로 156-12";
	// 실제 juso 검색 API 응답 기준 (roadAddr에는 참고항목이 붙는다)
	private final JusoAddress address = new JusoAddress(JUSO_ADDRESS + " (서교동)", JUSO_ADDRESS,
		"1144012000", "114403112014", "0", "156", "12");
	private final Document kakaoDocument = new Document("서울 마포구 서교동 352-3", "126.9245", "37.5571",
		new RoadAddress("서울 마포구 동교로 156-12"));

	@Test
	@DisplayName("juso 주소 검색과 좌표 조회가 성공하면 juso 주소와 WGS84 좌표를 반환한다")
	void jusoSuccess() {
		given(jusoClient.searchAddress(RAW)).willReturn(Optional.of(address));
		given(jusoClient.findCoordinate(address)).willReturn(Optional.of(new JusoCoordinate("953000.0", "1952000.0")));

		PlaceLocation result = resolver.resolve(RAW);

		assertThat(result.roadAddress()).isEqualTo(JUSO_ADDRESS);
		assertThat(result.hasCoordinate()).isTrue();
		then(kakaoLocalClient).shouldHaveNoInteractions();
	}

	@Test
	@DisplayName("좌표 조회만 실패하면 juso 주소는 저장하고 좌표는 비운다 (fallback 꺼짐)")
	void coordinateFailed() {
		given(jusoClient.searchAddress(RAW)).willReturn(Optional.of(address));
		given(jusoClient.findCoordinate(address)).willReturn(Optional.empty());
		given(kakaoLocalClient.isEnabled()).willReturn(false);

		PlaceLocation result = resolver.resolve(RAW);

		assertThat(result.roadAddress()).isEqualTo(JUSO_ADDRESS);
		assertThat(result.hasCoordinate()).isFalse();
	}

	@Test
	@DisplayName("[임시 fallback] juso 좌표가 없으면 카카오 좌표를 쓰고, 주소는 juso 주소를 유지한다")
	void kakaoFallbackKeepsJusoAddress() {
		given(jusoClient.searchAddress(RAW)).willReturn(Optional.of(address));
		given(jusoClient.findCoordinate(address)).willThrow(new RuntimeException("not approved"));
		given(kakaoLocalClient.isEnabled()).willReturn(true);
		given(kakaoLocalClient.searchAddress(JUSO_ADDRESS)).willReturn(Optional.of(kakaoDocument));

		PlaceLocation result = resolver.resolve(RAW);

		assertThat(result.roadAddress()).isEqualTo(JUSO_ADDRESS);
		assertThat(result.latitude()).isEqualByComparingTo("37.5571");
		assertThat(result.longitude()).isEqualByComparingTo("126.9245");
	}

	@Test
	@DisplayName("[임시 fallback] juso가 모두 실패하면 카카오 주소와 좌표를 쓴다")
	void kakaoFallbackWithoutJuso() {
		given(jusoClient.searchAddress(RAW)).willThrow(new RuntimeException("timeout"));
		given(kakaoLocalClient.isEnabled()).willReturn(true);
		given(kakaoLocalClient.searchAddress(RAW)).willReturn(Optional.of(kakaoDocument));

		PlaceLocation result = resolver.resolve(RAW);

		assertThat(result.roadAddress()).isEqualTo("서울 마포구 동교로 156-12");
		assertThat(result.hasCoordinate()).isTrue();
		then(jusoClient).should(never()).findCoordinate(any());
	}

	@Test
	@DisplayName("모든 단계가 실패하면 입력 주소만 남기고 좌표는 비운다")
	void allFailed() {
		given(jusoClient.searchAddress(RAW)).willReturn(Optional.empty());
		given(kakaoLocalClient.isEnabled()).willReturn(true);
		given(kakaoLocalClient.searchAddress(anyString())).willThrow(new RuntimeException("401"));

		PlaceLocation result = resolver.resolve(RAW);

		assertThat(result.roadAddress()).isEqualTo(RAW);
		assertThat(result.hasCoordinate()).isFalse();
	}

	@Test
	@DisplayName("juso 좌표 값이 숫자가 아니면 좌표 없음으로 처리한다")
	void invalidCoordinate() {
		given(jusoClient.searchAddress(RAW)).willReturn(Optional.of(address));
		given(jusoClient.findCoordinate(address)).willReturn(Optional.of(new JusoCoordinate("", "")));
		given(kakaoLocalClient.isEnabled()).willReturn(false);

		assertThat(resolver.resolve(RAW).hasCoordinate()).isFalse();
	}

	@Test
	@DisplayName("주소가 비어 있으면 외부 API를 호출하지 않는다")
	void blank() {
		assertThat(resolver.resolve(" ").hasCoordinate()).isFalse();
		then(jusoClient).shouldHaveNoInteractions();
		then(kakaoLocalClient).shouldHaveNoInteractions();
	}
}
