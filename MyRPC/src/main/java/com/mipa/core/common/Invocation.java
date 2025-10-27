package com.mipa.core.common;

import java.io.Serializable;

//todo 序列化的可扩展
public class Invocation implements Serializable {

	private String interfaceName;
	private String methodName;
	private Class[] parameterTypes;
	private Object[] parammeters;

	public Invocation(){};
	public Invocation(String interfaceName, String methodName, Class[] parameterTypes, Object[] parammeters) {
		this.interfaceName = interfaceName;
		this.methodName = methodName;
		this.parameterTypes = parameterTypes;
		this.parammeters = parammeters;
	}

	public String getInterfaceName() {
		return interfaceName;
	}

	public String getMethodName() {
		return methodName;
	}

	public Class[] getParameterTypes() {
		return parameterTypes;
	}

	public Object[] getParammeters() {
		return parammeters;
	}
}
