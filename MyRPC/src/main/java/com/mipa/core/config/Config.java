package com.mipa.core.config;

import com.mipa.core.serializer.BinarySerializer;
import com.mipa.core.serializer.JsonDataSerializer;
import com.mipa.core.serializer.KryoSerializer;
import com.mipa.core.serializer.Serializer;

public class Config {

	public  String RemoteRegisterHost = "localhost";
	public  Integer RemoteRegisterPort = 2181;

	public Serializer serializer = new KryoSerializer();


	private static class innerClass {
		private static final Config ptr = new Config();
	}

	private Config() {
	}

	public static Config getInstance() {
		return innerClass.ptr;
	}
}
