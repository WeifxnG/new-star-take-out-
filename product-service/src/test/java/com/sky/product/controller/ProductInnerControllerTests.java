package com.sky.product.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.sky.common.api.dto.ProductDTO;
import com.sky.common.api.dto.ProductDetailDTO;
import com.sky.common.api.result.Result;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class ProductInnerControllerTests {

    @Test
    void getByIdBlockHandlerReturnsTooManyRequestsStatus() {
        ProductInnerController controller = new ProductInnerController(null);

        ResponseEntity<Result<ProductDTO>> response =
                controller.getByIdBlockHandler(1L, mock(BlockException.class));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isZero();
    }

    @Test
    void getDishByIdBlockHandlerReturnsTooManyRequestsStatus() {
        ProductInnerController controller = new ProductInnerController(null);

        ResponseEntity<Result<ProductDetailDTO>> response =
                controller.getDishByIdBlockHandler(1L, mock(BlockException.class));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isZero();
    }

    @Test
    void getSetmealByIdBlockHandlerReturnsTooManyRequestsStatus() {
        ProductInnerController controller = new ProductInnerController(null);

        ResponseEntity<Result<ProductDetailDTO>> response =
                controller.getSetmealByIdBlockHandler(1L, mock(BlockException.class));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isZero();
    }
}
