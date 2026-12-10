package org.sopt.makers.crew.main.external.juso.config;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import reactor.netty.http.client.HttpClient;

@Configuration
public class JusoWebClientConfig {
	// 등록 API 응답을 오래 붙잡지 않도록 짧게 둔다. 실패 시 좌표 없이 등록된다.
	private static final int TIMEOUT_MILLIS = 3000;
	private static final int TIMEOUT_SECONDS = 3;

	@Bean
	public WebClient jusoWebClient(JusoClientProperties properties) {
		return WebClient.builder()
			.baseUrl(properties.getUrl())
			.clientConnector(new ReactorClientHttpConnector(createHttpClient()))
			.build();
	}

	private HttpClient createHttpClient() {
		return HttpClient.create()
			.option(ChannelOption.CONNECT_TIMEOUT_MILLIS, TIMEOUT_MILLIS)
			.responseTimeout(Duration.ofSeconds(TIMEOUT_SECONDS))
			.doOnConnected(conn -> conn
				.addHandlerLast(new ReadTimeoutHandler(TIMEOUT_SECONDS))
				.addHandlerLast(new WriteTimeoutHandler(TIMEOUT_SECONDS))
			);
	}
}
