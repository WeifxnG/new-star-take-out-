package com.sky.order.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.sky.common.api.result.Result;
import com.sky.vo.OrderSubmitVO;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class OrderControllerTests {

    @Test
    void submitBlockHandlerReturnsTooManyRequestsStatus() {
        OrderController controller = new OrderController(null);

        ResponseEntity<Result<OrderSubmitVO>> response =
                controller.submitBlockHandler(null, mock(BlockException.class));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isZero();
    }
}
