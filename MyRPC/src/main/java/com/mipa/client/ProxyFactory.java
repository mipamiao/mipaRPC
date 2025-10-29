package com.mipa.client;

import com.mipa.core.common.Invocation;
import com.mipa.core.common.URL;
import com.mipa.core.connect.netty.NettyClient;
import com.mipa.loadbalance.*;
import com.mipa.register.MapRemoteRegister;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ProxyFactory {

	private static final Map<String, CircuitBreaker> breakerMap = new ConcurrentHashMap<>();

	public static  <T> T getProxy(Class interfaceClass){
		//todo 用户配置如何进行代理, error-callback，服务容错与重试，服务mock

		breakerMap.putIfAbsent(interfaceClass.getName(), new CircuitBreaker());
		Object proxyInstance =  Proxy.newProxyInstance(interfaceClass.getClassLoader(), new Class[]{interfaceClass}, new InvocationHandler() {
			@Override
			public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {



				Invocation invocation = new Invocation(interfaceClass.getName(), method.getName(), method.getParameterTypes(), args);
				//HttpClient httpClient = new HttpClient();

				List<URL> urls = MapRemoteRegister.getInstance().get(interfaceClass.getName());

				LoadBalancer balancer = new WeightedRoundRobin();
				URL url = balancer.select(urls);

				NettyClient client = new NettyClient(url);

				CircuitBreaker breaker = breakerMap.get(interfaceClass.getName());

				if (!breaker.allowRequest()) {
					throw new RuntimeException("服务熔断，拒绝调用");
				}

				try {
					Object result = client.sendAndReceive(invocation);
					breaker.recordSuccess();
					return result;
				} catch (Exception e) {
					breaker.recordFailure();
					throw e;
				}
			}
		});

		return (T) proxyInstance;
	}
}
