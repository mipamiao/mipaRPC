package com.mipa.core.connect.netty;

import com.mipa.core.common.RpcFrame;
import com.mipa.core.config.Config;
import com.mipa.core.utils.FrameTypeconvert;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;

public class RpcEncoder extends MessageToByteEncoder<RpcFrame> {
	@Override
	protected void encode(ChannelHandlerContext ctx, RpcFrame frame, ByteBuf out) {
		out.writeInt(frame.getMagicNumber());
		out.writeByte(frame.getVersion());
		out.writeByte(FrameTypeconvert.convert(frame.getFrameType()));
		out.writeLong(frame.getRequestId());
		out.writeInt(frame.getKey().length);
		out.writeBytes(frame.getKey());

		byte[] data = frame.getData();
		byte[] compressedData = Config.getInstance().compressor.compress(data);
		out.writeInt(compressedData.length);
		out.writeBytes(compressedData);
	}
}
