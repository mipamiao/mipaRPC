package com.mipa.core.common;

import java.io.Serializable;

public class RpcRequest implements Serializable {
	private Long requestId;
	private Invocation invocation;

	public RpcRequest(){};

	public RpcRequest(Long requestId, Invocation invocation) {
		this.requestId = requestId;
		this.invocation = invocation;
	}

	public Long getRequestId() {
		return requestId;
	}

	public Invocation getInvocation() {
		return invocation;
	}
}
