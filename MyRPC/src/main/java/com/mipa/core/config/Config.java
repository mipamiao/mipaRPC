package com.mipa.core.config;

import com.mipa.core.compressor.Compressor;
import com.mipa.core.compressor.GzipCompressor;
import com.mipa.core.compressor.Lz4Compressor;
import com.mipa.core.serializer.BinarySerializer;
import com.mipa.core.serializer.JsonDataSerializer;
import com.mipa.core.serializer.KryoSerializer;
import com.mipa.core.serializer.Serializer;

public class Config {

	public  String RemoteRegisterHost = "localhost";
	public  Integer RemoteRegisterPort = 2181;
	public  Integer ConnectPoolMaxSize = 10;

	public String keyStorePath = "C:/Users/mipa/Downloads/127.0.0.1.keystore";
	public String keyStorePwd = "mipamipa";

	public String CAPath = "C:/Users/mipa/Downloads/127.0.0.1.crt";
	public String CAPwd = "mipamipa";

	public String server_secret = "mipamipa";

	public Double rateLimit = 10.0;

	public Integer breakerFailureThreshold = 10;
	public Integer breakerRetryTimePeriod = 5;

	public Serializer serializer = new KryoSerializer();
	public Compressor compressor = new Lz4Compressor();

	private static class innerClass {
		private static final Config ptr = new Config();
	}

	private Config() {
	}

	public static Config getInstance() {
		return innerClass.ptr;
	}
}
