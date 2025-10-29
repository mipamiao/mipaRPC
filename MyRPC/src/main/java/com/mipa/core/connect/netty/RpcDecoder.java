package com.mipa.core.connect.netty;

import com.mipa.core.common.RpcFrame;
import com.mipa.core.config.Config;
import com.mipa.core.enums.FrameType;
import com.mipa.core.utils.FrameTypeconvert;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;

import java.util.List;

public class RpcDecoder extends ByteToMessageDecoder {
	@Override
	protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) {

		in.markReaderIndex();
		if (in.readableBytes() < 18) return;

		int magic = in.readInt();
		byte version = in.readByte();
		FrameType type = FrameTypeconvert.convert(in.readByte());
		long requestId = in.readLong();

		int keyLen = in.readInt();
		if(in.readableBytes() < keyLen){
			in.resetReaderIndex();
			return;
		}
		byte[] key = new byte[keyLen];
		in.readBytes(key);

		int dataLen = in.readInt();
		if (in.readableBytes() < dataLen) {
			in.resetReaderIndex();
			return;
		}
		byte[] data = new byte[dataLen];
		in.readBytes(data);

		byte[] decompressedData = Config.getInstance().compressor.decompress(data);
		RpcFrame frame = new RpcFrame(version, type, requestId, decompressedData.length, decompressedData);
		frame.setKey(key);
		out.add(frame);
	}
}
