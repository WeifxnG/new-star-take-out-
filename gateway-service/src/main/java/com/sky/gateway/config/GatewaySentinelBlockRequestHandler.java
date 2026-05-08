package com.sky.gateway.config;

import com.alibaba.csp.sentinel.adapter.gateway.sc.callback.BlockRequestHandler;
import com.sky.common.api.result.Result;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class GatewaySentinelBlockRequestHandler implements BlockRequestHandler {

    private static final String BLOCK_MESSAGE = "\u8bf7\u6c42\u8fc7\u4e8e\u9891\u7e41\uff0c\u8bf7\u7a0d\u540e\u518d\u8bd5";

    private static final HttpStatus BLOCK_STATUS = HttpStatus.TOO_MANY_REQUESTS;

    private static final MediaType RESPONSE_CONTENT_TYPE = MediaType.APPLICATION_JSON;

    @Override
    public Mono<ServerResponse> handleRequest(ServerWebExchange exchange, Throwable throwable) {
        return ServerResponse.status(BLOCK_STATUS)
                .contentType(RESPONSE_CONTENT_TYPE)
                .body(BodyInserters.fromValue(Result.error(BLOCK_MESSAGE)));
    }
}
