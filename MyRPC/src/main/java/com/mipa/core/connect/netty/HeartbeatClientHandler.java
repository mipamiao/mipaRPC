package com.mipa.core.connect.netty;

import com.mipa.core.common.RpcFrame;
import com.mipa.core.common.RpcFrameFactory;
import com.mipa.core.enums.FrameType;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;

public class HeartbeatClientHandler extends ChannelInboundHandlerAdapter {

	private static final Logger log = LoggerFactory.getLogger(HeartbeatClientHandler.class);

	@Override
	public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
		if (evt instanceof IdleStateEvent) {
			IdleStateEvent event = (IdleStateEvent) evt;

			if (event.state() == IdleState.WRITER_IDLE) {
				log.debug("10秒内无读写，发送心跳: PING");
				ctx.writeAndFlush(RpcFrameFactory.HeartBeat("PING"));
			}
		} else {
			super.userEventTriggered(ctx, evt);
		}
	}

	@Override
	public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

		if(msg instanceof RpcFrame frame){
			if(frame.getFrameType() == FrameType.Heartbeat){
				log.debug("收到服务器消息: " + new String(frame.getData(), StandardCharsets.UTF_8));
			}else ctx.fireChannelRead(msg);
		}
	}
}
