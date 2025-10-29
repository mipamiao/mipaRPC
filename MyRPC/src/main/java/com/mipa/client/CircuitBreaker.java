package com.mipa.client;

import com.mipa.core.config.Config;

public class CircuitBreaker {
	private final int failureThreshold = Config.getInstance().breakerFailureThreshold;
	private final long retryTimePeriod = Config.getInstance().breakerRetryTimePeriod;
	private int failureCount = 0;
	private long lastFailureTime = 0;
	private State state = State.CLOSED;

	private enum State {CLOSED, OPEN, HALF_OPEN}

	public synchronized boolean allowRequest() {
		long now = System.currentTimeMillis();
		switch (state) {
			case OPEN:
				if (now - lastFailureTime > retryTimePeriod) {
					state = State.HALF_OPEN;
					return true;
				} else return false;
			default: return true;
		}
	}

	public synchronized void recordSuccess() {
		failureCount = 0;
		state = State.CLOSED;
	}

	public synchronized void recordFailure() {
		failureCount++;
		lastFailureTime = System.currentTimeMillis();
		if (failureCount >= failureThreshold) state = State.OPEN;
	}
}

