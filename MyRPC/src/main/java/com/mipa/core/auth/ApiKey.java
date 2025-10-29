package com.mipa.core.auth;

import com.mipa.core.common.RpcFrame;
import com.mipa.core.config.Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;


public class ApiKey {

	private static final SecureRandom random = new SecureRandom();
	private static final Logger log = LoggerFactory.getLogger(ApiKey.class);

	public static byte[] generate(RpcFrame frame){
		byte[] hmac;
		try {
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(new SecretKeySpec(Config.getInstance().server_secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
			hmac = mac.doFinal(frame.getData());
			log.info("apikey 生成成功 " + Arrays.toString(hmac));
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException(e);
		} catch (InvalidKeyException e) {
			throw new RuntimeException(e);
		}
		return hmac;
	}

	public static Boolean verify(RpcFrame frame){
		byte[] trueKey = generate(frame);
		if(Arrays.equals(trueKey, frame.getKey())){
			log.info("apikey 校验成功 " + Arrays.toString(trueKey));
			return true;
		}
		return false;
	}

}
