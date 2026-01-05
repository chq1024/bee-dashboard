package com.b2.boot.core.common;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Response<T> {

    private String code;
    private String message;
    private T data;

    public Response(T data) {
        this.code = B2Const.SUCCESS_CODE;
        this.message = B2Const.SUCCESS_MESSAGE;
        this.data = data;
    }

    public Response(String code,String message,T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }
}
