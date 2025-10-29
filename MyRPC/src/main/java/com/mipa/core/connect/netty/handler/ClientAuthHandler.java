package com.mipa.core.connect.netty.handler;

import com.mipa.core.auth.ApiKey;
import com.mipa.core.common.RpcFrame;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import io.netty.channel.SimpleChannelInboundHandler;

public class ClientAuthHandler extends ChannelOutboundHandlerAdapter {

	@Override
	public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
		if (msg instanceof RpcFrame frame) {
			byte[] key = ApiKey.generate(frame);
			frame.setKey(key);
			//super.write(ctx, frame, promise);
		}
		super.write(ctx, msg, promise);
	}
}
