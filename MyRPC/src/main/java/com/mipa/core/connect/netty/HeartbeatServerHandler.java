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

public class HeartbeatServerHandler extends ChannelInboundHandlerAdapter {
	private static final Logger log = LoggerFactory.getLogger(HeartbeatServerHandler.class);

	@Override
	public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
		if (evt instanceof IdleStateEvent) {
			IdleStateEvent e = (IdleStateEvent) evt;
			if (e.state() == IdleState.READER_IDLE) {
				log.debug("客户端超时未发送心跳，关闭连接");
				ctx.close();
			}
		}
	}

	@Override
	public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
		if(msg instanceof RpcFrame frame){
			if (frame.getFrameType() == FrameType.Heartbeat) {
				log.debug("收到心跳消息: " + new String(frame.getData(), StandardCharsets.UTF_8));
				ctx.writeAndFlush(RpcFrameFactory.HeartBeat("PONG"));
			}else ctx.fireChannelRead(msg);
		}
	}
}