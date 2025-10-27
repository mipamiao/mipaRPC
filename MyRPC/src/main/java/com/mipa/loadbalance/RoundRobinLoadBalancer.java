package com.mipa.loadbalance;

import com.mipa.core.common.URL;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class RoundRobinLoadBalancer implements LoadBalancer {
	private final AtomicInteger idx = new AtomicInteger(0);

	@Override
	public URL select(List<URL> instances) {
		if (instances == null || instances.isEmpty()) return null;
		int i = Math.abs(idx.getAndIncrement() % instances.size());
		return instances.get(i);
	}
}
