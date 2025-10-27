package com.mipa.core.common;

import org.apache.catalina.Host;

public class URL {
	private String hostName;
	private Integer port;
	private Integer weight = 1;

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

	public String getAddr(){
		return hostName + ":" + port;
	}

	public static URL parseAddr(String addr) {

		var results = addr.split(":");
		String hostName = results[0];
		Integer port = Integer.valueOf(results[1]);
		return new URL(hostName, port);
	}

	@Override
	public String toString() {
		return "URL{" +
				"hostName='" + hostName + '\'' +
				", port=" + port +
				'}';
	}

	public Integer getWeight() {
		return weight;
	}
}
