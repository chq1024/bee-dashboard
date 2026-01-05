package com.b2.boot.core.common;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class B2Exception extends RuntimeException{
    private String code;
    private String message;

    public B2Exception(String code,String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public B2Exception(String message) {
        this(B2Const.ERROR_CODE,message);
    }
}
