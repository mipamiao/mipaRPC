package com.mipa.core.common;

import java.io.Serializable;

public class RpcResponse implements Serializable {
	public Object result;
	public String error;

	public RpcResponse(){};

	public Object getResult() {
		return result;
	}

	public void setResult(Object result) {
		this.result = result;
	}

	public String getError() {
		return error;
	}

	public void setError(String error) {
		this.error = error;
	}

	public RpcResponse(Object result) {
		this.result = result;
	}

	public RpcResponse(Object result, String error) {
		this.result = result;
		this.error = error;
	}
}
