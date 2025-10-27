package com.mipa.core.compressor;

import net.jpountz.lz4.LZ4Compressor;
import net.jpountz.lz4.LZ4Factory;
import net.jpountz.lz4.LZ4SafeDecompressor;

import java.nio.ByteBuffer;
import java.util.Arrays;

public class Lz4Compressor extends Compressor {
	private static final LZ4Factory factory = LZ4Factory.fastestInstance();

	@Override
	public byte[] compress(byte[] data) {
		LZ4Compressor compressor = factory.fastCompressor();
		int maxLen = compressor.maxCompressedLength(data.length);
		byte[] compressed = new byte[maxLen];
		int compressedLen = compressor.compress(data, 0, data.length, compressed, 0, maxLen);

		ByteBuffer buffer = ByteBuffer.allocate(4 + compressedLen);
		buffer.putInt(data.length);
		buffer.put(compressed, 0, compressedLen);
		return buffer.array();
	}

	@Override
	public byte[] decompress(byte[] data) {
		ByteBuffer buffer = ByteBuffer.wrap(data);
		int originalLength = buffer.getInt();
		byte[] compressed = new byte[data.length - 4];
		buffer.get(compressed);

		LZ4SafeDecompressor decompressor = factory.safeDecompressor();
		byte[] restored = new byte[originalLength];
		decompressor.decompress(compressed, 0, compressed.length, restored, 0);
		return restored;
	}
}

