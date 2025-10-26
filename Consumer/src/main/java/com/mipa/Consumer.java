package com.mipa;

import com.mipa.client.ProxyFactory;

public class Consumer {
	public static void main(String[] args) {
		HelloService helloService = ProxyFactory.getProxy(HelloService.class);
		String result = helloService.sayHello("mipa");

		System.out.println(result);
	}
}
