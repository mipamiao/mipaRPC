package com.mipa.core.compressor;

public abstract class Compressor {
	public abstract byte[] compress(byte[] data);
	public abstract byte[] decompress(byte[] data);
}
