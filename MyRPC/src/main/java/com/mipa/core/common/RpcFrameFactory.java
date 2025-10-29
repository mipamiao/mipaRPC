package com.mipa.core.common;

import com.mipa.core.auth.ApiKey;
import com.mipa.core.enums.FrameType;

import java.nio.charset.StandardCharsets;

public class RpcFrameFactory {

	public static RpcFrame HeartBeat(String value) {
		byte[] data = value.getBytes(StandardCharsets.UTF_8);
		return new RpcFrame((byte) 0x01,
				FrameType.Heartbeat, 0L, data.length, data);
	}

	public static RpcFrame Request(byte[] data) {
		long requestId = System.nanoTime();
		RpcFrame frame = new RpcFrame((byte) 0x01,
				FrameType.Request, requestId, data.length, data);
		//frame.setKey(ApiKey.generate(frame));
		return frame;
	}

	public static RpcFrame Response(long requestId, byte[] data) {
		return new RpcFrame((byte) 0x01,
				FrameType.Response, requestId, data.length, data);
	}
}
