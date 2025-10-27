package com.mipa.loadbalance;

import com.mipa.core.common.URL;

import java.util.List;

public interface LoadBalancer {
	URL select(List<URL> instances);
}