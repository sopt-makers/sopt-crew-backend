package org.sopt.makers.crew.main.external.kakao.config;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;

import io.netty.channel.ChannelOption;
import reactor.netty.http.client.HttpClient;

/**
 * [임시] 카카오 로컬 API WebClient
 * TODO: 좌표제공 API 승인 후 prod 배포 전에 제거한다.
 */
@Configuration
public class KakaoLocalWebClientConfig {
	private static final int TIMEOUT_MILLIS = 3000;

	@Bean
	public WebClient kakaoLocalWebClient(KakaoLocalProperties properties) {
		String url = properties.getUrl() == null ? "https://dapi.kakao.com" : properties.getUrl();
		return WebClient.builder()
			.baseUrl(url)
			.clientConnector(new ReactorClientHttpConnector(HttpClient.create()
				.option(ChannelOption.CONNECT_TIMEOUT_MILLIS, TIMEOUT_MILLIS)
				.responseTimeout(Duration.ofMillis(TIMEOUT_MILLIS))))
			.build();
	}
}
