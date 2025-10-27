package com.mipa.loadbalance;

import com.mipa.core.common.URL;

import java.util.List;

public class WeightedRoundRobin implements LoadBalancer {
	private static class Node {
		final URL  url;
		final int weight;
		int current;

		Node(URL url, int weight) {
			this.url = url;
			this.weight = weight;
			this.current = 0;
		}
	}

	private List<URL> urls;

	private List<Node> nodes;
	private int totalWeight;


	public void setNodes(List<URL> urls) {
		this.nodes = urls.stream().map(item -> new Node(item, item.getWeight())).toList();
		totalWeight = urls.stream().map(URL::getWeight).toList().stream().reduce(0, Integer::sum);
	}

	public URL select() {
		Node selected = null;

		for (Node node : nodes) {
			node.current += node.weight;

			if (selected == null || node.current > selected.current) {
				selected = node;
			}
		}

		if (selected == null) {
			throw new IllegalStateException("No nodes available");
		}

		selected.current -= totalWeight;
		return selected.url;
	}

	@Override
	public URL select(List<URL> instances) {
		if (urls == null || urls != instances) {
			setNodes(instances);
		}
		return select();
	}
}
