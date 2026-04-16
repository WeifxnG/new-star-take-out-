package com.sky.common.api.client;

import com.sky.common.api.dto.ProductDTO;
import com.sky.common.api.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 商品服务 Feign 客户端。
 */
@FeignClient(name = "product-service", path = "/product/inner")
public interface ProductFeignClient {

    /**
     * 按 ID 查询商品信息。
     *
     * @param id 商品 ID
     * @return 商品信息统一返回体
     */
    @GetMapping("/{id}")
    Result<ProductDTO> getById(@PathVariable("id") Long id);
}
