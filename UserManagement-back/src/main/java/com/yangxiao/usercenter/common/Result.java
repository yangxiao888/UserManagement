package com.yangxiao.usercenter.common;

import com.yangxiao.usercenter.common.Exception.BusinessException;
import lombok.Data;
import java.io.Serializable;

/**
 * 后端统一返回结果
 * @param <T>
 * @author 潇哥
 */
@Data
public class Result<T> implements Serializable {

    private int code; //编码：0成功，1和其它数字为失败
    private T data; //数据
    private String msg; //错误信息
    private String description;//详细描述



/*    public static <T> Result<T> success() {
        Result<T> result = new Result<T>();
        result.code = 0;
        result.msg = "ok";
        return result;
    }*/

    /*public static <T> Result<T> error(String msg) {
        Result result = new Result();
        result.msg = msg;
        result.code = 1;
        return result;
    }*/
    /**
     * 成功
     *
     * @param object
     * @return
     * @param <T>
     */
    public static <T> Result<T> success(T object) {
        Result<T> result = new Result<T>();
        result.code = 0;
        result.data = object;
        result.msg = "success";
        result.description = "";
        return result;
    }

    /**
     * 失败
     * @param errorCode
     * @return
     * @param <T>
     */
/*    public static <T> Result<T> error(ErrorCode errorCode) {
        Result<T> result = new Result<T>();
        result.code = errorCode.getCode();
        result.data = null;
        result.msg = errorCode.getMsg();
        result.description = errorCode.getDescription();
        return result;
    }*/
    public static Result error(ErrorCode errorCode,String description) {
        Result result = new Result();
        result.code = errorCode.getCode();
        result.data = null;
        result.msg = errorCode.getMsg();
        result.description = description;
        return result;
    }

    public static Result error(BusinessException e) {
        Result result = new Result();
        result.code = e.getCode();
        result.data = null;
        result.msg = e.getMessage();
        result.description = e.getDescription();
        return result;
    }

    /*public static Result error(int errorCode,String msg,String description) {
        Result result = new Result();
        result.code = errorCode;
        result.data = null;
        result.msg = msg;
        result.description = description;
        return result;
    }
*/

}

