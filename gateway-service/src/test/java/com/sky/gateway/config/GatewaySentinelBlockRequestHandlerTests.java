package com.sky.gateway.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.ServerResponse;

class GatewaySentinelBlockRequestHandlerTests {

    @Test
    void handleRequestReturnsTooManyRequestsJsonResponse() {
        GatewaySentinelBlockRequestHandler handler = new GatewaySentinelBlockRequestHandler();

        ServerResponse response = handler.handleRequest(null, new RuntimeException("blocked")).block();

        assertThat(response).isNotNull();
        assertThat(response.statusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(MediaType.APPLICATION_JSON.isCompatibleWith(response.headers().getContentType())).isTrue();
    }
}
