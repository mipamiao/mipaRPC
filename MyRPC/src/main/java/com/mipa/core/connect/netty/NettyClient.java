package com.mipa.core.connect.netty;

import com.mipa.core.common.*;
import com.mipa.core.config.Config;
import com.mipa.core.enums.FrameType;
import com.mipa.core.serializer.BinarySerializer;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.timeout.IdleStateHandler;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class NettyClient {

	private Channel channel;
	private URL url;
	private final Map<Long, CompletableFuture<Object>> pendingRequests = new ConcurrentHashMap<>();

	public NettyClient(URL url) throws InterruptedException {
		try {
			this.url = url;
			channel = ConnectionPool.getInstance().acquire(url, pendingRequests);
		} catch (TimeoutException e) {
			e.printStackTrace();
			throw new RuntimeException(e);
		}
	}

	public Object sendAndReceive(Invocation invocation) throws Exception {

		RpcRequest request = new RpcRequest(invocation);
		byte[] reqData = Config.getInstance().serializer.serialize(request);

		RpcFrame requestFrame = RpcFrameFactory.Request(reqData);

		CompletableFuture<Object> future = new CompletableFuture<>();
		pendingRequests.put(requestFrame.getRequestId(), future);

		channel.writeAndFlush(requestFrame);

		Object response = future.get(3, TimeUnit.SECONDS);
		pendingRequests.remove(requestFrame.getRequestId());
		return response;
	}

	public void release() {
		ConnectionPool.getInstance().release(url, channel);
	}
}
