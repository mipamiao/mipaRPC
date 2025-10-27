package com.mipa.loadbalance;

import com.mipa.core.common.URL;

import java.util.List;
import java.util.Random;

public class RandomLoadBalancer implements LoadBalancer {
	private final Random random = new Random();

	public URL select(List<URL> instances) {
		return instances.get(random.nextInt(instances.size()));
	}
}

