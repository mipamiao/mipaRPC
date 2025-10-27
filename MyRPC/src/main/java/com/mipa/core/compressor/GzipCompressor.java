package com.mipa.core.compressor;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class GzipCompressor extends Compressor{
	@Override
	public byte[] compress(byte[] data) {
		if (data == null || data.length == 0) return data;
		try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
			 GZIPOutputStream gzip = new GZIPOutputStream(baos)) {
			gzip.write(data);
			gzip.finish();
			return baos.toByteArray();
		} catch (IOException e) {
			e.printStackTrace();
			throw new RuntimeException("GZIP 压缩失败", e);
		}
	}

	@Override
	public byte[] decompress(byte[] data) {
		if (data == null || data.length == 0) return data;
		try (ByteArrayInputStream bais = new ByteArrayInputStream(data);
			 GZIPInputStream gzip = new GZIPInputStream(bais);
			 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
			byte[] buf = new byte[1024];
			int len;
			while ((len = gzip.read(buf)) != -1) {
				baos.write(buf, 0, len);
			}
			return baos.toByteArray();
		} catch (IOException e) {
			e.printStackTrace();
			throw new RuntimeException("GZIP 解压失败", e);
		}
	}
}
