package com.b2.boot.core.common;

public interface B2RpcClient<Q extends B2Request,R extends B2Response> {
   R execute(Q request);
}
