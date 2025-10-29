package com.mipa.core.connect.netty;

import com.mipa.core.config.Config;
import com.mipa.core.connect.netty.handler.RateLimitingHandler;
import com.mipa.core.connect.netty.handler.ServerAuthHandler;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.timeout.IdleStateHandler;
import io.netty.util.CharsetUtil;

import javax.net.ssl.KeyManagerFactory;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.util.concurrent.TimeUnit;

public class NettyServer {

	public void start(String hostName, Integer port){
		EventLoopGroup bossGroup = new NioEventLoopGroup(1);
		EventLoopGroup workerGroup = new NioEventLoopGroup();

		String keyStoreFile = Config.getInstance().keyStorePath;
		String keyStorePassword = Config.getInstance().keyStorePwd;

		try {
			FileInputStream fis = new FileInputStream(keyStoreFile);
			KeyStore ks = KeyStore.getInstance("JKS");
			ks.load(fis, keyStorePassword.toCharArray());
			fis.close();

			KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
			kmf.init(ks, keyStorePassword.toCharArray());

			SslContext sslCtx = SslContextBuilder.forServer(kmf).build();

			ServerBootstrap bootstrap = new ServerBootstrap();
			bootstrap.group(bossGroup, workerGroup)
					.channel(NioServerSocketChannel.class)
					.option(ChannelOption.SO_BACKLOG, 128)
					.childOption(ChannelOption.SO_KEEPALIVE, true)
					.childHandler(new ChannelInitializer<SocketChannel>() {
						@Override
						protected void initChannel(SocketChannel ch) {
							ChannelPipeline pipeline = ch.pipeline();
							pipeline.addLast(sslCtx.newHandler(ch.alloc()));
							pipeline.addLast(new IdleStateHandler(15, 0, 0, TimeUnit.SECONDS));
							pipeline.addLast(new RpcEncoder());
							pipeline.addLast(new RpcDecoder());
							pipeline.addLast(new HeartbeatServerHandler());
							pipeline.addLast(new ServerAuthHandler());
							pipeline.addLast(new RateLimitingHandler());
							pipeline.addLast(new NettyServerHandler());
						}
					});
			ChannelFuture cf = bootstrap.bind(hostName,port).sync();
			cf.channel().closeFuture().sync();
		} catch (InterruptedException e) {
			throw new RuntimeException(e);
		} catch (FileNotFoundException e) {
			throw new RuntimeException(e);
		} catch (CertificateException e) {
			throw new RuntimeException(e);
		} catch (KeyStoreException e) {
			throw new RuntimeException(e);
		} catch (IOException e) {
			throw new RuntimeException(e);
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException(e);
		} catch (UnrecoverableKeyException e) {
			throw new RuntimeException(e);
		} finally {

			bossGroup.shutdownGracefully();
			workerGroup.shutdownGracefully();
		}
	}
}



