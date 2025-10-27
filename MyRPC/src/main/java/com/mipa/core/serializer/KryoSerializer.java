package com.mipa.core.serializer;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.mipa.core.common.RpcRequest;
import com.mipa.core.common.RpcResponse;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class KryoSerializer extends com.mipa.core.serializer.Serializer {

	private final Map<Class<?>, Serializer<?>> customSerializers = new ConcurrentHashMap<>();
	private static final ThreadLocal<Kryo> kryoThreadLocal = ThreadLocal.withInitial(() -> {
		Kryo kryo = new Kryo();
		kryo.setRegistrationRequired(false);
		return kryo;
	});

	public <T> void registerSerializer(Class<T> type, Serializer<T> serializer) {
		customSerializers.put(type, serializer);
		kryoThreadLocal.get().register(type, serializer);
	}

	@Override
	public byte[] serialize(Object obj) {
		Kryo kryo = kryoThreadLocal.get();
		Serializer<?> serializer = customSerializers.get(obj.getClass());
		if (serializer != null && kryo.getRegistration(obj.getClass()) == null) {
			kryo.register(obj.getClass(), serializer);
		}

		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		Output output = new Output(baos);
		kryo.writeObject(output, obj);
		output.close();
		return baos.toByteArray();
	}

	@Override
	public <T> T deserialize(byte[] bytes, Class<T> clazz) {
		Kryo kryo = kryoThreadLocal.get();
		Serializer<?> serializer = customSerializers.get(clazz);
		if (serializer != null && kryo.getRegistration(clazz) == null) {
			kryo.register(clazz, serializer);
		}

		Input input = new Input(new ByteArrayInputStream(bytes));
		T obj = kryo.readObject(input, clazz);
		input.close();
		return obj;
	}
}

