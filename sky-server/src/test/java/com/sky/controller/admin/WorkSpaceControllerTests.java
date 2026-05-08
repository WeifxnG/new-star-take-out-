package com.sky.controller.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.sky.result.Result;
import com.sky.vo.BusinessDataVO;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class WorkSpaceControllerTests {

    @Test
    void businessDataBlockHandlerReturnsTooManyRequestsStatus() {
        WorkSpaceController controller = new WorkSpaceController();

        ResponseEntity<Result<BusinessDataVO>> response =
                controller.businessDataBlockHandler(mock(BlockException.class));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isZero();
    }
}
