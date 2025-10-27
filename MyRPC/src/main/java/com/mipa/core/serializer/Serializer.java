package com.mipa.core.serializer;

import java.io.*;

public abstract class Serializer {
	public abstract byte[] serialize(Object obj) throws IOException ;
	public abstract <T> T deserialize(byte[] data, Class<T> clazz) throws IOException, ClassNotFoundException;
}
