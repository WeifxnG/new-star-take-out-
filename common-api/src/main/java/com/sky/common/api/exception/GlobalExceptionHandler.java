package com.sky.common.api.exception;

import com.sky.common.api.result.Result;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 微服务全局异常处理，统一 Feign 与业务异常返回结构。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FeignException.class)
    public Result<Object> handleFeignException(FeignException ex) {
        log.error("Feign 调用异常, status={}, message={}", ex.status(), ex.getMessage());
        return Result.error("远程服务调用失败");
    }

    @ExceptionHandler(Exception.class)
    public Result<Object> handleException(Exception ex) {
        log.error("系统异常", ex);
        return Result.error(ex.getMessage() == null ? "系统繁忙，请稍后重试" : ex.getMessage());
    }
}
