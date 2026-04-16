package com.sky.order.controller;

import com.sky.common.api.client.ProductFeignClient;
import com.sky.common.api.constant.HeaderConstants;
import com.sky.common.api.dto.OrderSubmitRequestDTO;
import com.sky.common.api.dto.ProductDTO;
import com.sky.common.api.result.Result;
import com.sky.common.api.vo.OrderSubmitVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单接口控制器。
 *
 * <p>阶段4通过 OpenFeign 调用商品服务，阶段5依赖网关透传的用户头信息。</p>
 */
@RestController
@RequestMapping("/order")
public class OrderController {

    private final ProductFeignClient productFeignClient;

    /**
     * 构造方法注入。
     *
     * @param productFeignClient 商品服务 Feign 客户端
     */
    public OrderController(ProductFeignClient productFeignClient) {
        this.productFeignClient = productFeignClient;
    }

    /**
     * 提交订单（简化版）。
     *
     * @param requestDTO 下单请求
     * @param request HTTP 请求
     * @return 下单结果
     */
    @PostMapping("/submit")
    public Result<OrderSubmitVO> submit(@Valid @RequestBody OrderSubmitRequestDTO requestDTO,
                                        HttpServletRequest request) {
        Result<ProductDTO> productResult = productFeignClient.getById(requestDTO.productId());
        if (productResult == null || productResult.getCode() == null
                || productResult.getCode() != 1 || productResult.getData() == null) {
            return Result.error("商品信息查询失败");
        }

        ProductDTO product = productResult.getData();
        BigDecimal unitPrice = product.price() == null ? BigDecimal.ZERO : product.price();
        BigDecimal totalAmount = unitPrice.multiply(BigDecimal.valueOf(requestDTO.quantity()));

        String userId = request.getHeader(HeaderConstants.X_USER_ID);
        if (userId == null || userId.isBlank()) {
            userId = "unknown";
        }

        OrderSubmitVO orderSubmitVO = new OrderSubmitVO(
                "ORD" + System.currentTimeMillis(),
                product.name(),
                requestDTO.quantity(),
                totalAmount,
                userId
        );
        return Result.success(orderSubmitVO);
    }
}
