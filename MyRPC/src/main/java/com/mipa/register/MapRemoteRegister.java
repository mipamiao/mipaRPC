package com.mipa.register;

import com.mipa.core.common.URL;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//todo 节点挂掉和新加的检测（心跳机制）， 注册中心的消费者本地缓存（数据更新和缓存一致性和三大问题）
public class MapRemoteRegister {

	private static Map<String, List<URL>> map = new HashMap<>();

	public static void regist(String interfaceName, URL url){
		List<URL> list = map.get(interfaceName);
		if(list == null)list = new ArrayList<>();
		list.add(url);
		map.put(interfaceName, list);
	}

	public static List<URL> get(String interfaceName){
		return map.get(interfaceName);
	}
}
