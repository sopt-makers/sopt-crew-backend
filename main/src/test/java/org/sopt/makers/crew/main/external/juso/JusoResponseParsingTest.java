package org.sopt.makers.crew.main.external.juso;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.sopt.makers.crew.main.external.juso.dto.JusoAddress;
import org.sopt.makers.crew.main.external.juso.dto.JusoCoordinate;
import org.sopt.makers.crew.main.external.juso.dto.JusoResponse;
import org.sopt.makers.crew.main.global.util.CoordinateConverter;
import org.sopt.makers.crew.main.global.util.CoordinateConverter.LatLng;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

class JusoResponseParsingTest {

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	@DisplayName("실제 도로명주소 검색 API 응답을 파싱한다")
	void parseSearchResponse() throws Exception {
		// 2026-12-05 실제 호출 응답 (일부 필드 생략)
		String body = """
			{"results":{"common":{"countPerPage":"1","errorMessage":"정상","errorCode":"0","totalCount":"1","currentPage":"1"},
			"juso":[{"siNm":"서울특별시","buldSlno":"12","roadAddr":"서울특별시 마포구 동교로 156-12 (서교동)",
			"admCd":"1144012000","rnMgtSn":"114403112014","roadAddrPart1":"서울특별시 마포구 동교로 156-12",
			"buldMnnm":"156","udrtYn":"0","rn":"동교로"}]}}
			""";

		JusoResponse<JusoAddress> response = objectMapper.readValue(body, new TypeReference<>() {
		});

		assertThat(response.isSuccess()).isTrue();
		JusoAddress address = response.items().get(0);
		assertThat(address.normalizedAddress()).isEqualTo("서울특별시 마포구 동교로 156-12");
		assertThat(address.admCd()).isEqualTo("1144012000");
		assertThat(address.rnMgtSn()).isEqualTo("114403112014");
		assertThat(address.udrtYn()).isEqualTo("0");
		assertThat(address.buldMnnm()).isEqualTo("156");
		assertThat(address.buldSlno()).isEqualTo("12");
	}

	@Test
	@DisplayName("실제 좌표제공 API 응답을 파싱하고 WGS84로 변환하면 같은 건물의 위경도가 나온다")
	void parseCoordinateResponse() throws Exception {
		// 2026-12-07 실제 호출 응답 (서울 마포구 동교로 156-12)
		String body = """
			{"results":{"common":{"errorMessage":"정상","errorCode":"0","totalCount":"1"},
			"juso":[{"rnMgtSn":"114403112014","entY":"1950797.6603397","entX":"948750.9314572001","buldSlno":"12",
			"buldMnnm":"156","bdMgtSn":"1144012000103520003020596","udrtYn":"0","admCd":"1144012000","bdNm":"코이멕스빌딩"}]}}
			""";

		JusoResponse<JusoCoordinate> response = objectMapper.readValue(body, new TypeReference<>() {
		});

		assertThat(response.isSuccess()).isTrue();
		JusoCoordinate coordinate = response.items().get(0);
		LatLng latLng = CoordinateConverter.utmkToWgs84(
			Double.parseDouble(coordinate.entX()), Double.parseDouble(coordinate.entY()));

		// 같은 주소의 카카오 로컬 API 좌표: 37.5551017740435, 126.919770198707
		assertThat(latLng.latitude().doubleValue()).isCloseTo(37.5551018, within(1e-5));
		assertThat(latLng.longitude().doubleValue()).isCloseTo(126.9197702, within(1e-5));
	}
}
