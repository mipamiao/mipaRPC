package com.mipa.core.common;

import java.io.Serializable;

public class RpcResponse implements Serializable {
	public Long requestId;
	public Object result;
	public String error;

	public RpcResponse(){};

	public RpcResponse(Long requestId, Object result, String error) {
		this.requestId = requestId;
		this.result = result;
		this.error = error;
	}

	public RpcResponse(Long requestId, Object result) {
		this.requestId = requestId;
		this.result = result;
	}

	public Object getResult() {
		return result;
	}

	public Long getRequestId() {
		return requestId;
	}

	public String getError() {
		return error;
	}
}
