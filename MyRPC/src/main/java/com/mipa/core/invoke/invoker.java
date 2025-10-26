package com.mipa.core.invoke;

import com.mipa.core.common.Invocation;
import com.mipa.core.common.RpcRequest;
import com.mipa.register.LocalRegister;

import java.io.ObjectInputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class invoker {

	public static Object invoke(RpcRequest req) throws NoSuchMethodException, InstantiationException,
			IllegalAccessException, InvocationTargetException {
		Invocation invocation = req.getInvocation();
		String interfaceName = invocation.getInterfaceName();

		Class classImpl = LocalRegister.get(interfaceName, "1.0");//todo 默认的版本号设置 配置项

		Method method = classImpl.getMethod(invocation.getMethodName(), invocation.getParameterTypes());
		Object result = method.invoke(classImpl.newInstance(), invocation.getParammeters());//todo这里一定是newinstance吗

		return result;
	}
}
