package com.sky.user.controller.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.sky.common.api.result.Result;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class ShopControllerTests {

    @Test
    void blockHandlerReturnsTooManyRequestsStatus() {
        ShopController controller = new ShopController(null);

        ResponseEntity<Result<Integer>> response =
                controller.getStatusBlockHandler(mock(BlockException.class));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isZero();
    }
}
