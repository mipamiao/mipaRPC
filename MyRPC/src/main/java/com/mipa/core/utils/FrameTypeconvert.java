package com.mipa.core.utils;

import com.mipa.core.enums.FrameType;

public class FrameTypeconvert {
	public static byte convert(FrameType type) {
		if (type == FrameType.Request) return 0x01;
		else if (type == FrameType.Response) return 0x02;
		else return 0x03;
	}

	public static FrameType convert(byte number) {
		if (number == 0x01) return FrameType.Request;
		else if (number == 0x02) return FrameType.Response;
		else return FrameType.Heartbeat;
	}
}
