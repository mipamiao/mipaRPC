package com.mipa;

import com.mipa.client.ProxyFactory;
import com.mipa.register.MapRemoteRegister;

public class Consumer {
	public static void main(String[] args) {

		MapRemoteRegister.getInstance().watch(HelloService.class.getName());

		HelloService helloService = ProxyFactory.getProxy(HelloService.class);
		String result = helloService.sayHello("mipa");

		System.out.println(result);
	}
}
