package com.mipa.client;

import com.mipa.core.common.Invocation;
import com.mipa.core.common.URL;
import com.mipa.core.connect.netty.NettyClient;
import com.mipa.loadbanlance.LoadBanlance;
import com.mipa.core.connect.http2.HttpClient;
import com.mipa.register.MapRemoteRegister;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;

public class ProxyFactory {

	public static  <T> T getProxy(Class interfaceClass){
		//todo 用户配置如何进行代理, error-callback，服务容错与重试，服务mock

		Object proxyInstance =  Proxy.newProxyInstance(interfaceClass.getClassLoader(), new Class[]{interfaceClass}, new InvocationHandler() {
			@Override
			public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {



				Invocation invocation = new Invocation(interfaceClass.getName(), method.getName(), method.getParameterTypes(), args);
				HttpClient httpClient = new HttpClient();

//				List<URL> urls = MapRemoteRegister.get(interfaceClass.getName());
//
//				URL url = LoadBanlance.random(urls);

				NettyClient client = new NettyClient("localhost", 8080);

				Object result = client.sendAndReceive(invocation);

				return result;

			}
		});

		return (T) proxyInstance;
	}
}
