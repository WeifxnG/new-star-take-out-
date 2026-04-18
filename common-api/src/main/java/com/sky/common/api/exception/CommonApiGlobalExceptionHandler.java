package com.sky.common.api.exception;

import com.sky.common.api.result.Result;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Common API global exception handler for microservice modules.
 *
 * <p>Class name is intentionally unique to avoid bean name collisions with
 * service-local handlers such as sky-server's GlobalExceptionHandler.</p>
 */
@Slf4j
@RestControllerAdvice
public class CommonApiGlobalExceptionHandler {

    @ExceptionHandler(FeignException.class)
    public Result<Object> handleFeignException(FeignException ex) {
        log.error("Feign call failed, status={}, message={}", ex.status(), ex.getMessage());
        return Result.error("Remote service invocation failed");
    }

    @ExceptionHandler(Exception.class)
    public Result<Object> handleException(Exception ex) {
        log.error("System exception", ex);
        return Result.error(ex.getMessage() == null ? "System busy, please retry later" : ex.getMessage());
    }
}