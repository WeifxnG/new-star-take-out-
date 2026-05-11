package com.sky.product.controller.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.sky.common.api.result.Result;
import com.sky.entity.Category;
import java.util.List;
import org.junit.jupiter.api.Test;

class CategoryControllerTests {

    @Test
    void categoryListBlockHandlerReturnsRateLimitMessage() {
        CategoryController controller = new CategoryController(null);

        Result<List<Category>> result = controller.categoryListBlockHandler(1, mock(BlockException.class));

        assertThat(result.getCode()).isZero();
        assertThat(result.getMsg()).isEqualTo("商品分类接口被限流");
    }
}
