package com.mipa.server;

import com.mipa.core.executor.LimitExecutor;

import java.util.concurrent.Executor;

public class ExecutorMgr {
	private ExecutorMgr() {};

	private static class innerClass {
		private static final ExecutorMgr instance = new ExecutorMgr();
	}

	public static ExecutorMgr getInstance() {
		return innerClass.instance;
	}

	private final LimitExecutor orderExecutor = new LimitExecutor(16,  "orderExecutor", 1024);

	public LimitExecutor getOrderExecutor() {
		return orderExecutor;
	}
}
