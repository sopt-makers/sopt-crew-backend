package org.sopt.makers.crew.main.external.juso;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class JusoCoordinateRateLimiterTest {

	@Test
	@DisplayName("연속 호출은 최소 간격만큼 기다린다")
	void interval() {
		JusoCoordinateRateLimiter limiter = new JusoCoordinateRateLimiter();

		long start = System.currentTimeMillis();
		assertThat(limiter.acquire()).isTrue();
		assertThat(limiter.acquire()).isTrue();
		long elapsed = System.currentTimeMillis() - start;

		assertThat(elapsed).isGreaterThanOrEqualTo(JusoCoordinateRateLimiter.MIN_INTERVAL_MILLIS - 20);
	}

	@Test
	@DisplayName("대기 시간이 한도를 넘으면 호출을 포기한다")
	void giveUp() {
		// 시간을 멈추고 대기를 생략해, 같은 시점에 요청이 몰린 상황을 만든다.
		JusoCoordinateRateLimiter limiter = new JusoCoordinateRateLimiter() {
			@Override
			long currentTimeMillis() {
				return 0L;
			}

			@Override
			void sleep(long millis) {
			}
		};

		// 대기 0, 500, 1000, 1500, 2000ms → 허용 / 2500ms → 한도(2000ms) 초과로 포기
		for (int i = 0; i < 5; i++) {
			assertThat(limiter.acquire()).isTrue();
		}
		assertThat(limiter.acquire()).isFalse();
	}
}
