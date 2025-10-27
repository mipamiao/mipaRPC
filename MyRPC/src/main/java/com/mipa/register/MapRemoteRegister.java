package com.mipa.register;

import com.mipa.core.common.URL;
import com.mipa.core.config.Config;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.framework.recipes.cache.PathChildrenCache;
import org.apache.curator.retry.ExponentialBackoffRetry;
import org.apache.zookeeper.CreateMode;

import java.util.*;
import java.util.stream.Collectors;

//todo 节点挂掉和新加的检测（心跳机制）， 注册中心的消费者本地缓存（数据更新和缓存一致性和三大问题）
public class MapRemoteRegister {

	private static Map<String, List<URL>> map = new HashMap<>();

	private final CuratorFramework client;

	public void regist(String interfaceName, URL url) {

		String servicePath = "/rpc/" + interfaceName;

		try {
			if (client.checkExists().forPath(servicePath) == null) {
				client.create().creatingParentsIfNeeded().withMode(CreateMode.PERSISTENT)
						.forPath(servicePath);
			}

			String instancePath = servicePath + "/" + url.getAddr();
			if (client.checkExists().forPath(instancePath) == null) {
				client.create().withMode(CreateMode.EPHEMERAL)
						.forPath(instancePath);
			}
			System.out.println("服务注册成功：" + instancePath);

		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	public void watch(String interfaceName) {
		String servicePath = "/rpc/" + interfaceName;


		PathChildrenCache cache = new PathChildrenCache(client, servicePath, true);

		cache.getListenable().addListener((curatorClient, event) -> {
			switch (event.getType()) {
				case INITIALIZED:
				case CHILD_ADDED:
				case CHILD_REMOVED:
				case CHILD_UPDATED:
					refreshInstances(interfaceName, cache);
					break;
				default:
					break;
			}
		});

		try {
			cache.start(PathChildrenCache.StartMode.BUILD_INITIAL_CACHE);

		} catch (Exception e) {
			throw new RuntimeException(e);
		}


		refreshInstances(interfaceName, cache);
	}

	private void refreshInstances(String interfaceName, PathChildrenCache cache) {
		String servicePath = "/rpc/" + interfaceName;
		List<URL> updated = cache.getCurrentData().stream()
				.map(childData -> URL.parseAddr(childData.getPath().substring(servicePath.length() + 1)))
				.collect(Collectors.toList());

		map.put(interfaceName, Collections.unmodifiableList(updated));
		System.out.println("服务列表更新：" + updated);
	}

	public  List<URL> get(String interfaceName){
		return Optional.ofNullable(map.get(interfaceName)).orElse(Collections.emptyList());
	}



	private static class innerClass{
		private static final MapRemoteRegister ptr = new MapRemoteRegister();
	}

	public static MapRemoteRegister getInstance(){
		return innerClass.ptr;
	}

	private MapRemoteRegister(){
		client = CuratorFrameworkFactory.newClient(
				Config.getInstance().RemoteRegisterHost + ":" + Config.getInstance().RemoteRegisterPort,
				new ExponentialBackoffRetry(1000, 3)
		);
		client.start();
	}


}
