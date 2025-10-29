package com.mipa.core.common;

import com.mipa.core.enums.FrameType;
import com.mipa.core.utils.FrameTypeconvert;

public class RpcFrame {
	private Integer magicNumber;
	private byte version;
	private FrameType frameType;
	private Long requestId;
	private Integer dataLen;
	private byte[] data;
	private byte[] key;

	public byte[] getKey() {
		return key;
	}

	public void setKey(byte[] key) {
		this.key = key;
	}

	public RpcFrame(byte version, FrameType frameType, Long requestId, Integer dataLen, byte[] data) {
		this.magicNumber = 0x23239090;
		this.version = version;
		this.frameType = frameType;
		this.requestId = requestId;
		this.dataLen = dataLen;
		this.data = data;
		this.key = new byte[0];
	}

	public Integer getMagicNumber() {
		return magicNumber;
	}

	public void setMagicNumber(Integer magicNumber) {
		this.magicNumber = magicNumber;
	}

	public byte getVersion() {
		return version;
	}

	public void setVersion(byte version) {
		this.version = version;
	}

	public FrameType getFrameType() {
		return frameType;
	}

	public void setFrameType(FrameType frameType) {
		this.frameType = frameType;
	}

	public Long getRequestId() {
		return requestId;
	}

	public void setRequestId(Long requestId) {
		this.requestId = requestId;
	}

	public Integer getDataLen() {
		return dataLen;
	}

	public void setDataLen(Integer dataLen) {
		this.dataLen = dataLen;
	}

	public byte[] getData() {
		return data;
	}

	public void setData(byte[] data) {
		this.data = data;
	}
}
