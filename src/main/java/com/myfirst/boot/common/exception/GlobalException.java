package com.myfirst.boot.common.exception;

import com.myfirst.boot.common.result.R;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalException {

    @ExceptionHandler(RuntimeException.class)
    public R<?> runtimeException(RuntimeException e) {
        return R.fail(500, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public R<?> exception(Exception e) {
        e.printStackTrace();
        return R.fail(500, "服务器异常");
    }
}