package com.sky.gateway.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.HttpMessageWriter;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.reactive.function.server.HandlerStrategies;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.reactive.result.view.ViewResolver;

class GatewayBlockExceptionHandlerTest {

    @Test
    void shouldReturnJsonBodyWhenGatewayIsBlocked() {
        GatewaySentinelBlockRequestHandler handler = new GatewaySentinelBlockRequestHandler();
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/user/order/historyOrders").build());

        ServerResponse response = handler.handleRequest(exchange, new RuntimeException("blocked")).block();

        assertThat(response).isNotNull();
        response.writeTo(exchange, new ServerResponse.Context() {
            @Override
            public List<HttpMessageWriter<?>> messageWriters() {
                return HandlerStrategies.withDefaults().messageWriters();
            }

            @Override
            public List<ViewResolver> viewResolvers() {
                return HandlerStrategies.withDefaults().viewResolvers();
            }
        }).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(MediaType.APPLICATION_JSON.isCompatibleWith(exchange.getResponse().getHeaders().getContentType()))
                .isTrue();
        assertThat(exchange.getResponse().getBodyAsString().block())
                .contains("\u8bf7\u6c42\u8fc7\u4e8e\u9891\u7e41\uff0c\u8bf7\u7a0d\u540e\u518d\u8bd5");
    }
}
