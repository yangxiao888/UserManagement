package com.yangxiao.usercenter.common.Exception;

import com.yangxiao.usercenter.common.ErrorCode;
import com.yangxiao.usercenter.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理类
 *
 * @author  潇哥
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public Result businessExeptionHandler(BusinessException e){
        log.error("businessExeption"+e.getMessage()+e.getDescription(),e);
        //return Result.error(e.getCode(),e.getMessage(),e.getDescription());
        return Result.error(e);
    }

    @ExceptionHandler(RuntimeException.class)
    public Result exceptionHandler(RuntimeException e){
        log.error("RuntimeExeption",e);
        return Result.error(ErrorCode.SYSTEM_ERROR,"");
    }
}
