package com.sky.product.controller;

import com.sky.common.api.dto.ProductDTO;
import com.sky.common.api.result.Result;
import com.sky.product.service.ProductCatalogService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品对外接口控制器。
 *
 * <p>阶段7用于跑通“登录->商品列表->下单”的最小链路。</p>
 */
@RestController
@RequestMapping("/product")
public class ProductController {

    private final ProductCatalogService productCatalogService;

    /**
     * 构造方法注入。
     *
     * @param productCatalogService 商品目录服务
     */
    public ProductController(ProductCatalogService productCatalogService) {
        this.productCatalogService = productCatalogService;
    }

    /**
     * 查询商品列表。
     *
     * @return 商品列表
     */
    @GetMapping("/list")
    public Result<List<ProductDTO>> list() {
        return Result.success(productCatalogService.listProducts());
    }
}
