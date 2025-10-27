package com.mipa.core.serializer;

import java.io.*;

public class BinarySerializer extends Serializer {

	public byte[] serialize(Object obj) throws IOException {
		try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
			 ObjectOutputStream oos = new ObjectOutputStream(bos)) {
			oos.writeObject(obj);
			oos.flush();
			return bos.toByteArray();
		}
	}

	public <T> T deserialize(byte[] data, Class<T> clazz)
			throws IOException, ClassNotFoundException {
		try (ByteArrayInputStream bis = new ByteArrayInputStream(data);
			 ObjectInputStream ois = new ObjectInputStream(bis)) {
			Object obj = ois.readObject();
			return clazz.cast(obj);
		}
	}
}
