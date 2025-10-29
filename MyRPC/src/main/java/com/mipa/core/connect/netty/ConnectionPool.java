package com.mipa.core.connect.netty;

import com.mipa.core.common.URL;
import com.mipa.core.config.Config;
import com.mipa.core.connect.netty.handler.ClientAuthHandler;
import com.mipa.core.connect.netty.handler.RateLimitingHandler;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import io.netty.handler.timeout.IdleStateHandler;

import javax.net.ssl.SSLException;
import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ConnectionPool {

	private final Map<URL, BlockingQueue<Channel>> pool = new ConcurrentHashMap<>();
	private final Map<URL, AtomicInteger> counts = new ConcurrentHashMap<>();

	private volatile boolean isShutdown = false;

	public Channel acquire(URL url, Map<Long, CompletableFuture<Object>> pendingRequests) throws InterruptedException, TimeoutException {

		if (isShutdown) {
			throw new IllegalStateException("Connection pool is already shutdown");
		}

		BlockingQueue<Channel> queue = pool.computeIfAbsent(url, k -> new LinkedBlockingQueue<>());
		AtomicInteger count = counts.computeIfAbsent(url, k -> new AtomicInteger(0));
		Channel channel;
		while ((channel = queue.poll()) != null) {
			if (channel.isActive()) return channel;
			else count.decrementAndGet();
		}

		if(count.get() < Config.getInstance().ConnectPoolMaxSize){
			synchronized (queue){
				if (count.get() < Config.getInstance().ConnectPoolMaxSize) {
					channel = createNewChannel(url, pendingRequests);
					count.incrementAndGet();
					return channel;
				}
			}
		}

		channel = queue.poll(3, TimeUnit.SECONDS);
		if (channel == null || !channel.isActive()) {
			throw new TimeoutException("Acquire connection timeout or channel inactive");
		}
		return channel;

	}

	private Channel createNewChannel(URL url, Map<Long, CompletableFuture<Object>> pendingRequests) {
		EventLoopGroup group = new NioEventLoopGroup();
		Bootstrap bootstrap = new Bootstrap();
		File trustCert = new File(Config.getInstance().CAPath);

		try {
			SslContext sslCtx = SslContextBuilder.forClient()
					.trustManager(InsecureTrustManagerFactory.INSTANCE)
					.build();
			bootstrap.group(group)
					.channel(NioSocketChannel.class)
					.option(ChannelOption.TCP_NODELAY, true)
					.handler(new ChannelInitializer<SocketChannel>() {
						@Override
						protected void initChannel(SocketChannel ch) {
							ChannelPipeline p = ch.pipeline();
							p.addLast(sslCtx.newHandler(ch.alloc(), url.getHostName(), url.getPort()));
							p.addLast(new IdleStateHandler(0, 10, 0, TimeUnit.SECONDS));
							p.addLast(new RpcEncoder());
							p.addLast(new RpcDecoder());
							p.addLast(new HeartbeatClientHandler());
							p.addLast(new ClientAuthHandler());
							p.addLast(new NettyClientHandler(pendingRequests));
						}
					});
		} catch (SSLException e) {
			throw new RuntimeException(e);
		}

		try {
			return bootstrap.connect(url.getHostName(), url.getPort()).sync().channel();
		} catch (InterruptedException e) {
			throw new RuntimeException(e);
		}
	}

	public void release(URL url, Channel channel) {
		if (channel != null && channel.isActive()) {
			pool.get(url).offer(channel);
		}
	}

	public void shutdown() {
		isShutdown = true;

		for (Map.Entry<URL, BlockingQueue<Channel>> entry : pool.entrySet()) {
			BlockingQueue<Channel> queue = entry.getValue();
			Channel channel;
			while ((channel = queue.poll()) != null) {
				if (channel.isActive()) {
					channel.close(); // 异步关闭
				}
			}
		}

		pool.clear();
		counts.clear();
	}

	private static class innerClass {
		private static final ConnectionPool ptr = new ConnectionPool();
	}
	private ConnectionPool(){}
	public  static ConnectionPool getInstance(){
		return innerClass.ptr;
	}
}
