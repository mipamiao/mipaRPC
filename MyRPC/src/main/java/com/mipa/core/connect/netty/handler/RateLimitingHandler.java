package com.mipa.core.connect.netty.handler;

import com.google.common.util.concurrent.RateLimiter;
import com.mipa.core.common.RpcFrame;
import com.mipa.core.common.RpcFrameFactory;
import com.mipa.core.common.RpcResponse;
import com.mipa.core.config.Config;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

public class RateLimitingHandler extends ChannelInboundHandlerAdapter {
	private final RateLimiter limiter = RateLimiter.create(Config.getInstance().rateLimit);

	@Override
	public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
		if (!limiter.tryAcquire()) {
			RpcFrame response = RpcFrameFactory.Response(
					((RpcFrame) msg).getRequestId(),
					Config.getInstance().serializer.serialize(
							new RpcResponse(null, "请求过多，请稍后重试")
					)
			);
			ctx.writeAndFlush(response);
			return;
		}
		super.channelRead(ctx, msg);
	}
}

