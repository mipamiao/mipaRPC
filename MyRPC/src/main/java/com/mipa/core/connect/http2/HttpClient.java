package com.mipa.core.connect.http2;

import com.mipa.core.common.Invocation;
import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;

public class HttpClient {

	public String send(String hostName, Integer port, Invocation invocation){
		//todo 读取用户配置使用什么组件来发送http请求
		try {
			URL url = new URL("http", hostName, port, "/");
			HttpURLConnection httpURLConnection  = (HttpURLConnection) url.openConnection();

			httpURLConnection.setRequestMethod("POST");
			httpURLConnection.setDoOutput(true);

			OutputStream outputStream = httpURLConnection.getOutputStream();
			ObjectOutputStream oos = new ObjectOutputStream(outputStream);

			oos.writeObject(invocation);
			oos.flush();
			oos.close();

			InputStream inputStream = httpURLConnection.getInputStream();
			String result = IOUtils.toString(inputStream);
			return result;
		} catch (MalformedURLException e) {
			throw new RuntimeException(e);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}

	}
}
