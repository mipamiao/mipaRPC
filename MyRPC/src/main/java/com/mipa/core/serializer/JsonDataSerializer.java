package com.mipa.core.serializer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class JsonDataSerializer extends Serializer {
	private  final ObjectMapper mapper = new ObjectMapper();

	@Override
	public byte[] serialize(Object obj) throws IOException {
		try {
			return mapper.writeValueAsString(obj).getBytes(StandardCharsets.UTF_8);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
			throw new RuntimeException("Serialization failed", e);
		}
	}

	@Override
	public <T> T deserialize(byte[] data, Class<T> clazz) throws IOException, ClassNotFoundException {
		try {
			var str = new String(data, StandardCharsets.UTF_8);
			return mapper.readValue(str , clazz);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
			throw new RuntimeException("Deserialization failed", e);
		}
	}

	public <T> void registerSerializer(Class<T> type, JsonSerializer<T> serializer) {
		SimpleModule module = new SimpleModule();
		module.addSerializer(type, serializer);
		mapper.registerModule(module);
	}

	public <T> void registerDeserializer(Class<T> type, JsonDeserializer<T> deserializer) {
		SimpleModule module = new SimpleModule();
		module.addDeserializer(type, deserializer);
		mapper.registerModule(module);
	}

}
