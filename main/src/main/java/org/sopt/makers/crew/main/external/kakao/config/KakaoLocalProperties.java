package org.sopt.makers.crew.main.external.kakao.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * [임시] 카카오 로컬 API 좌표 fallback 설정
 * TODO: 좌표제공 API 승인 후 prod 배포 전에 제거한다. (카카오 로컬 API 응답의 주소/좌표는 저장 불가 정책)
 */
@ConfigurationProperties(prefix = "external.kakao-local")
@Getter
@RequiredArgsConstructor
public class KakaoLocalProperties {
	private final boolean enabled;
	private final String url;
	private final String restApiKey;
}
