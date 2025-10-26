package com.mipa.core.connect.http2;

import com.mipa.core.common.Invocation;
import com.mipa.register.LocalRegister;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class HttpServerHandler {

	public void handler(HttpServletRequest req, HttpServletResponse resp){

		try {
			Invocation invocation =  (Invocation) new ObjectInputStream(req.getInputStream()).readObject();
			String interfaceName = invocation.getInterfaceName();

			Class classImpl = LocalRegister.get(interfaceName, "1.0");//todo 默认的版本号设置 配置项

			Method method = classImpl.getMethod(invocation.getMethodName(), invocation.getParameterTypes());
			String result = (String) method.invoke(classImpl.newInstance(), invocation.getParammeters());//todo这里一定是newinstance吗

			IOUtils.write(result, resp.getOutputStream());
		} catch (IOException | InstantiationException | IllegalAccessException e) {
			throw new RuntimeException(e);
		} catch (ClassNotFoundException e) {
			throw new RuntimeException(e);
		} catch (NoSuchMethodException e) {
			throw new RuntimeException(e);
		} catch (InvocationTargetException e) {
			throw new RuntimeException(e);
		}
	}
}

