package org.sopt.makers.crew.main.external.juso.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 행정안전부 도로명주소 API (business.juso.go.kr)
 * - searchKey: 도로명주소 검색 API 승인키
 * - coordKey: 좌표제공 API 승인키
 */
@ConfigurationProperties(prefix = "external.juso")
@Getter
@RequiredArgsConstructor
public class JusoClientProperties {
	private final String url;
	private final String searchKey;
	private final String coordKey;
}
