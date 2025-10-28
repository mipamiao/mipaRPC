package com.mipa.core.common;

import java.io.Serializable;

public class RpcRequest implements Serializable {
	private Invocation invocation;

	public RpcRequest(){};

	public RpcRequest(Invocation invocation) {
		this.invocation = invocation;
	}

	public Invocation getInvocation() {
		return invocation;
	}
}
