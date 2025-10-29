package com.mipa.core.connect.netty;

import com.mipa.core.common.RpcFrame;
import com.mipa.core.common.RpcResponse;
import com.mipa.core.config.Config;
import com.mipa.core.enums.FrameType;
import com.mipa.core.serializer.BinarySerializer;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class NettyClientHandler extends SimpleChannelInboundHandler<RpcFrame> {
	private static final Logger log = LoggerFactory.getLogger(NettyClientHandler.class);
	private final Map<Long, CompletableFuture<Object>> pendingRequests;

	public NettyClientHandler(Map<Long, CompletableFuture<Object>> pendingRequests) {
		this.pendingRequests = pendingRequests;
	}

	@Override
	protected void channelRead0(ChannelHandlerContext ctx, RpcFrame msg) {
		RpcFrame frame = msg;
		if (frame.getFrameType() == FrameType.Response) {
			try {
				RpcResponse resp = (RpcResponse) Config.getInstance().serializer.deserialize(frame.getData(), RpcResponse.class);
				log.info(resp.error);
				CompletableFuture<Object> future = pendingRequests.remove(msg.getRequestId());
				if (future != null) {
					future.complete(resp.getResult());
				}
			} catch (IOException e) {
				throw new RuntimeException(e);
			} catch (ClassNotFoundException e) {
				throw new RuntimeException(e);
			}
		}

	}
}

