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
import org.sopt.makers.crew.main.soptmap.service.dto.PlaceLocation;

class PlaceLocationResolverTest {

	private final JusoClient jusoClient = mock(JusoClient.class);
	private final PlaceLocationResolver resolver = new PlaceLocationResolver(jusoClient);

	private static final String RAW = "서울 마포구 동교로 156-12";
	private static final String JUSO_ADDRESS = "서울특별시 마포구 동교로 156-12";
	// 실제 juso 검색 API 응답 기준 (roadAddr에는 참고항목이 붙는다)
	private final JusoAddress address = new JusoAddress(JUSO_ADDRESS + " (서교동)", JUSO_ADDRESS,
		"1144012000", "114403112014", "0", "156", "12");
	// 실제 좌표제공 API 응답 (UTM-K)
	private final JusoCoordinate coordinate = new JusoCoordinate("948750.9314572001", "1950797.6603397");

	@Test
	@DisplayName("juso 주소 검색과 좌표 조회가 성공하면 juso 주소와 WGS84 좌표를 반환한다")
	void success() {
		given(jusoClient.searchAddress(RAW)).willReturn(Optional.of(address));
		given(jusoClient.findCoordinate(address)).willReturn(Optional.of(coordinate));

		PlaceLocation result = resolver.resolve(RAW);

		assertThat(result.roadAddress()).isEqualTo(JUSO_ADDRESS);
		assertThat(result.latitude().doubleValue()).isCloseTo(37.5551018, within(1e-5));
		assertThat(result.longitude().doubleValue()).isCloseTo(126.9197702, within(1e-5));
	}

	@Test
	@DisplayName("좌표 조회만 실패하면 juso 주소는 저장하고 좌표는 비운다")
	void coordinateFailed() {
		given(jusoClient.searchAddress(RAW)).willReturn(Optional.of(address));
		given(jusoClient.findCoordinate(address)).willReturn(Optional.empty());

		PlaceLocation result = resolver.resolve(RAW);

		assertThat(result.roadAddress()).isEqualTo(JUSO_ADDRESS);
		assertThat(result.hasCoordinate()).isFalse();
	}

	@Test
	@DisplayName("좌표 조회 중 예외가 나도 juso 주소는 저장하고 좌표는 비운다")
	void coordinateException() {
		given(jusoClient.searchAddress(RAW)).willReturn(Optional.of(address));
		given(jusoClient.findCoordinate(address)).willThrow(new RuntimeException("timeout"));

		PlaceLocation result = resolver.resolve(RAW);

		assertThat(result.roadAddress()).isEqualTo(JUSO_ADDRESS);
		assertThat(result.hasCoordinate()).isFalse();
	}

	@Test
	@DisplayName("주소 검색이 실패하면 입력 주소만 남기고 좌표 조회는 하지 않는다")
	void searchFailed() {
		given(jusoClient.searchAddress(RAW)).willThrow(new RuntimeException("timeout"));

		PlaceLocation result = resolver.resolve(RAW);

		assertThat(result.roadAddress()).isEqualTo(RAW);
		assertThat(result.hasCoordinate()).isFalse();
		then(jusoClient).should(never()).findCoordinate(any());
	}

	@Test
	@DisplayName("juso 좌표 값이 숫자가 아니면 좌표 없음으로 처리한다")
	void invalidCoordinate() {
		given(jusoClient.searchAddress(RAW)).willReturn(Optional.of(address));
		given(jusoClient.findCoordinate(address)).willReturn(Optional.of(new JusoCoordinate("", "")));

		assertThat(resolver.resolve(RAW).hasCoordinate()).isFalse();
	}

	@Test
	@DisplayName("주소가 비어 있으면 외부 API를 호출하지 않는다")
	void blank() {
		assertThat(resolver.resolve(" ").hasCoordinate()).isFalse();
		then(jusoClient).shouldHaveNoInteractions();
	}
}
