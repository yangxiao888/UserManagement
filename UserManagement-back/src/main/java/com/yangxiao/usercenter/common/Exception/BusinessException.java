package com.yangxiao.usercenter.common.Exception;

import com.yangxiao.usercenter.common.ErrorCode;

/**
 * 自定义异常类
 *
 * @author 潇哥
 */
public class BusinessException extends RuntimeException {

    private final int code;
    private final String description;

  /*  public BusinessException(int code, String msg, String description) {
        super(msg);
        this.code = code;
        this.description = description;
    }*/

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMsg());
        this.code = errorCode.getCode();
        this.description = errorCode.getDescription();
    }

    public BusinessException(ErrorCode errorCode, String description) {
        super(errorCode.getMsg());
        this.code = errorCode.getCode();
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
