package com.mipa.core.connect.netty;

import com.mipa.core.common.Invocation;
import com.mipa.core.common.RpcFrame;
import com.mipa.core.common.RpcRequest;
import com.mipa.core.config.Config;
import com.mipa.core.enums.FrameType;
import com.mipa.core.serializer.BinarySerializer;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class NettyClient {

	private final Bootstrap bootstrap;
	private Channel channel;
	private final Map<Long, CompletableFuture<Object>> pendingRequests = new ConcurrentHashMap<>();

	public NettyClient(String host, int port) throws InterruptedException {
		EventLoopGroup group = new NioEventLoopGroup();
		bootstrap = new Bootstrap();
		bootstrap.group(group)
				.channel(NioSocketChannel.class)
				.option(ChannelOption.TCP_NODELAY, true)
				.handler(new ChannelInitializer<SocketChannel>() {
					@Override
					protected void initChannel(SocketChannel ch) {
						ChannelPipeline p = ch.pipeline();
						p.addLast(new RpcEncoder());
						p.addLast(new RpcDecoder());
						p.addLast(new NettyClientHandler(pendingRequests));
					}
				});
		channel = bootstrap.connect(host, port).sync().channel();
	}

	public Object sendAndReceive(Invocation invocation) throws Exception {
		long requestId = System.nanoTime();
		RpcRequest request = new RpcRequest(requestId, invocation);

		CompletableFuture<Object> future = new CompletableFuture<>();
		pendingRequests.put(requestId, future);

		byte[] reqData = Config.getInstance().serializer.serialize(request);

		RpcFrame requestFrame = new RpcFrame((byte) 0x01,
				FrameType.Request, requestId, reqData.length, reqData);

		channel.writeAndFlush(requestFrame);

		Object response = future.get(3, TimeUnit.SECONDS);
		pendingRequests.remove(requestId);
		return response;
	}
}
