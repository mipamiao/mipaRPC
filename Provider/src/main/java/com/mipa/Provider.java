package com.mipa;

import com.mipa.core.common.URL;
import com.mipa.core.connect.http2.HttpServer;
import com.mipa.core.connect.netty.NettyServer;
import com.mipa.register.LocalRegister;
import com.mipa.register.MapRemoteRegister;

public class Provider {
	public static void main(String[] args) {

		LocalRegister.regist(HelloService.class.getName(), "1.0", HelloServiceImpl.class);


		URL url = new URL("localhost", 8081);//todo 获得ip地址
		MapRemoteRegister.getInstance().regist(HelloService.class.getName(), url);

//
//		HttpServer httpServer = new HttpServer();
//		httpServer.start("localhost", 8080);

		NettyServer server = new NettyServer();
		server.start(url.getHostName(), url.getPort());

	}
}
