package org.sopt.makers.crew.main.external.juso;

import java.util.Optional;
import java.util.regex.Pattern;

import org.sopt.makers.crew.main.external.juso.config.JusoClientProperties;
import org.sopt.makers.crew.main.external.juso.dto.JusoAddress;
import org.sopt.makers.crew.main.external.juso.dto.JusoCoordinate;
import org.sopt.makers.crew.main.external.juso.dto.JusoResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 행정안전부 도로명주소 API 클라이언트
 * - 좌표제공 API는 5초에 10건을 초과해 호출할 수 없다. (일괄 처리 시 호출 간격 조절 필요)
 * - 실패 시 예외를 던지지 않고 Optional.empty()를 반환한다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JusoClient {

	private static final String SEARCH_PATH = "/addrlink/addrLinkApi.do";
	private static final String COORD_PATH = "/addrlink/addrCoordApi.do";
	private static final String RESULT_TYPE_JSON = "json";
	// 검색어 필터링 (도로명주소 API 가이드): 특수문자와 SQL 예약어가 포함되면 보안장비가 IP를 차단할 수 있다.
	private static final String DISALLOWED_KEYWORD_CHARS = "[%=<>\\[\\]]";
	private static final Pattern SQL_KEYWORDS = Pattern.compile(
		"\\b(OR|SELECT|INSERT|DELETE|UPDATE|CREATE|DROP|EXEC|UNION|FETCH|DECLARE|TRUNCATE)\\b",
		Pattern.CASE_INSENSITIVE);

	private final WebClient jusoWebClient;
	private final JusoClientProperties properties;
	private final ObjectMapper objectMapper;

	public Optional<JusoAddress> searchAddress(String keyword) {
		String sanitized = sanitizeKeyword(keyword);
		String body = jusoWebClient.get()
			.uri(uriBuilder -> uriBuilder.path(SEARCH_PATH)
				.queryParam("confmKey", properties.getSearchKey())
				.queryParam("currentPage", 1)
				.queryParam("countPerPage", 1)
				.queryParam("keyword", sanitized)
				.queryParam("resultType", RESULT_TYPE_JSON)
				.build())
			.retrieve()
			.bodyToMono(String.class)
			.block();

		return firstItem(body, new TypeReference<JusoResponse<JusoAddress>>() {
		}, "search");
	}

	static String sanitizeKeyword(String keyword) {
		String withoutChars = keyword.replaceAll(DISALLOWED_KEYWORD_CHARS, " ");
		return SQL_KEYWORDS.matcher(withoutChars).replaceAll(" ").replaceAll("\\s+", " ").trim();
	}

	public Optional<JusoCoordinate> findCoordinate(JusoAddress address) {
		String body = jusoWebClient.get()
			.uri(uriBuilder -> uriBuilder.path(COORD_PATH)
				.queryParam("confmKey", properties.getCoordKey())
				.queryParam("admCd", address.admCd())
				.queryParam("rnMgtSn", address.rnMgtSn())
				.queryParam("udrtYn", address.udrtYn())
				.queryParam("buldMnnm", address.buldMnnm())
				.queryParam("buldSlno", address.buldSlno())
				.queryParam("resultType", RESULT_TYPE_JSON)
				.build())
			.retrieve()
			.bodyToMono(String.class)
			.block();

		return firstItem(body, new TypeReference<JusoResponse<JusoCoordinate>>() {
		}, "coord");
	}

	private <T> Optional<T> firstItem(String body, TypeReference<JusoResponse<T>> type, String api) {
		if (body == null) {
			log.warn("[juso:{}] empty body", api);
			return Optional.empty();
		}
		try {
			JusoResponse<T> response = objectMapper.readValue(body, type);
			if (!response.isSuccess()) {
				log.warn("[juso:{}] error response: {}", api, response.errorMessage());
				return Optional.empty();
			}
			return response.items().stream().findFirst();
		} catch (JsonProcessingException e) {
			log.warn("[juso:{}] failed to parse response: {}", api, e.getMessage());
			return Optional.empty();
		}
	}
}
