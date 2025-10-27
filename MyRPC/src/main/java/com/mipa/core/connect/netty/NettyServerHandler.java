package com.mipa.core.connect.netty;

import com.mipa.core.common.RpcFrame;
import com.mipa.core.common.RpcRequest;
import com.mipa.core.common.RpcResponse;
import com.mipa.core.config.Config;
import com.mipa.core.enums.FrameType;
import com.mipa.core.invoke.invoker;
import com.mipa.core.serializer.BinarySerializer;
import com.mipa.server.ExecutorMgr;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.util.CharsetUtil;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.TimeUnit;


public class NettyServerHandler extends SimpleChannelInboundHandler<RpcFrame> {
	@Override
	protected void channelRead0(ChannelHandlerContext channelHandlerContext, RpcFrame frame) throws Exception {
		ExecutorMgr.getInstance().getOrderExecutor().scheduleOneShot("requestId: " + frame.getRequestId(), new Runnable() {
			@Override
			public void run() {
				if (frame.getFrameType() == FrameType.Request) {
					RpcRequest request = null;
					try {
						request = Config.getInstance().serializer.deserialize(frame.getData(), RpcRequest.class);


						Object result = invoker.invoke(request);

						RpcResponse response = new RpcResponse(request.getRequestId(), result);
						byte[] respData = Config.getInstance().serializer.serialize(response);

						RpcFrame responseFrame = new RpcFrame(frame.getVersion(),
								FrameType.Response, frame.getRequestId(), respData.length, respData);
						channelHandlerContext.writeAndFlush(responseFrame);

					} catch (IOException | ClassNotFoundException | InvocationTargetException | NoSuchMethodException |
							 InstantiationException | IllegalAccessException e) {
						e.printStackTrace();
					}
				}
			}
		}, 0, TimeUnit.SECONDS);
	}
}
