//package com.mipa.core.serializer;
//
//import com.google.protobuf.ByteString;
//import com.mipa.core.common.Invocation;
//import com.mipa.core.common.RpcRequest;
//import com.mipa.core.common.RpcResponse;
//import com.mipa.core.proto.RpcProto;
//
//import java.io.IOException;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//
//public class ProtoBufSerializer extends Serializer{
//
//	private Serializer serializer = new KryoSerializer();
//
//	@Override
//	public byte[] serialize(Object obj) throws IOException {
//
//		if(obj instanceof RpcRequest request){
//			Invocation invocation = request.getInvocation();
//
//			List<ByteString> parameters = new ArrayList<>();
//			for (var item : invocation.getParammeters())
//				parameters.add(ByteString.copyFrom(serializer.serialize(item)));
//			RpcProto.Invocation protoInvocation = RpcProto.Invocation.newBuilder()
//					.setInterfaceName(invocation.getInterfaceName())
//					.setMethodName(invocation.getMethodName())
//					.setParameterTypes(ByteString.copyFrom(serializer.serialize(invocation.getParameterTypes())))
//					.setParameters(ByteString.copyFrom(serializer.serialize(invocation.getParammeters())))
//					.build();
//
//			RpcProto.RpcRequest protoRequest = RpcProto.RpcRequest.newBuilder()
//					.setRequestId(request.getRequestId())
//					.setInvocation(protoInvocation)
//					.build();
//
//			return protoRequest.toByteArray();
// 		}else if( obj instanceof RpcResponse response){
//			RpcProto.RpcResponse protoResponse = RpcProto.RpcResponse.newBuilder()
//					.setRequestId(response.getRequestId())
//					.setResult(ByteString.copyFrom(serializer.serialize(response.getResult())))
//					.setError(response.getError())
//					.build();
//			return protoResponse.toByteArray();
//		}
//		throw new IllegalArgumentException("Unsupported type");
//
//	}
//
//	@Override
//	public <T> T deserialize(byte[] data, Class<T> clazz) throws IOException, ClassNotFoundException {
//		try {
//			if( clazz == RpcRequest.class){
//				var protoRequest = RpcProto.RpcRequest.parseFrom(data);
//
//			}
//			if (clazz == RpcProto.RpcRequest.class) {
//				return clazz.cast(RpcProto.RpcRequest.parseFrom(data));
//			} else if (clazz == RpcProto.RpcResponse.class) {
//				return clazz.cast(RpcProto.RpcResponse.parseFrom(data));
//			}
//		} catch (Exception e) {
//			throw new RuntimeException(e);
//		}
//		throw new IllegalArgumentException("Unsupported type");
//	}
//}
