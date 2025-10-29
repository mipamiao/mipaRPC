package com.mipa.core.connect.netty.handler;

import com.mipa.core.auth.ApiKey;
import com.mipa.core.common.RpcFrame;
import com.mipa.core.common.RpcFrameFactory;
import com.mipa.core.common.RpcResponse;
import com.mipa.core.config.Config;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

public class ServerAuthHandler extends ChannelInboundHandlerAdapter {

	@Override
	public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
		if(msg instanceof RpcFrame frame){
			if(ApiKey.verify(frame))ctx.fireChannelRead(msg);
			else ctx.writeAndFlush(RpcFrameFactory.Response(frame.getRequestId(),
					Config.getInstance().serializer.serialize(new RpcResponse(null, "apikey 校验未通过"))));
		}
		ctx.fireChannelRead(msg);
	}
}
