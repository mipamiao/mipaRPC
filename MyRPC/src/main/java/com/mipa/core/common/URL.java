package com.mipa.core.common;

public class URL {
	private String hostName;
	private Integer port;

	public URL(String hostName, Integer port) {
		this.hostName = hostName;
		this.port = port;
	}

	public String getHostName() {
		return hostName;
	}

	public Integer getPort() {
		return port;
	}
}
