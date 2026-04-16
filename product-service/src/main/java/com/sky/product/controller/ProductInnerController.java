package com.sky.product.controller;

import com.sky.common.api.dto.ProductDTO;
import com.sky.common.api.result.Result;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品内部接口控制器。
 *
 * <p>该接口仅用于服务间调用，不涉及前端展示聚合逻辑。</p>
 */
@RestController
@RequestMapping("/product/inner")
public class ProductInnerController {

    /**
     * 根据商品ID查询商品基础信息。
     *
     * @param id 商品ID
     * @return 商品信息
     */
    @GetMapping("/{id}")
    public Result<ProductDTO> getById(@PathVariable("id") Long id) {
        BigDecimal dynamicPrice = BigDecimal.valueOf(19.9 + (id % 5));
        ProductDTO productDTO = new ProductDTO(id, "商品-" + id, dynamicPrice, 100);
        return Result.success(productDTO);
    }
}
