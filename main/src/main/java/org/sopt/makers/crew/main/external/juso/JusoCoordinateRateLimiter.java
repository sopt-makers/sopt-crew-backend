package org.sopt.makers.crew.main.external.juso;

import org.springframework.stereotype.Component;

/**
 * 좌표제공 API 호출 간격 제한기
 * - 좌표제공 API는 5초에 10건을 초과할 수 없다. (오류코드 E0007)
 * - 등록/수정/백필의 모든 좌표 호출이 이 제한기를 거쳐 최소 MIN_INTERVAL_MILLIS 간격으로 호출된다.
 * - 대기 시간이 MAX_WAIT_MILLIS를 넘으면 호출을 포기한다. (좌표 없이 저장 → 백필로 보완)
 * - 인스턴스 단위 제한이므로, 여러 인스턴스가 동시에 몰리는 경우까지 막지는 못한다.
 */
@Component
public class JusoCoordinateRateLimiter {

	static final long MIN_INTERVAL_MILLIS = 500;
	static final long MAX_WAIT_MILLIS = 2_000;

	private final Object lock = new Object();
	private long nextAvailableAt = 0L;

	/**
	 * 호출 슬롯을 예약하고, 차례가 될 때까지 기다린다.
	 *
	 * @return 호출해도 되면 true, 대기 한도를 넘었거나 인터럽트되면 false
	 */
	public boolean acquire() {
		long waitMillis;
		synchronized (lock) {
			long now = currentTimeMillis();
			long slot = Math.max(now, nextAvailableAt);
			waitMillis = slot - now;
			if (waitMillis > MAX_WAIT_MILLIS) {
				return false;
			}
			nextAvailableAt = slot + MIN_INTERVAL_MILLIS;
		}
		if (waitMillis <= 0) {
			return true;
		}
		try {
			sleep(waitMillis);
			return true;
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			return false;
		}
	}

	void sleep(long millis) throws InterruptedException {
		Thread.sleep(millis);
	}

	long currentTimeMillis() {
		return System.currentTimeMillis();
	}
}
