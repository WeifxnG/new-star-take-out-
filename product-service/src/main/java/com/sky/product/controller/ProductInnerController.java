package com.sky.product.controller;

import com.sky.common.api.dto.ProductDTO;
import com.sky.common.api.dto.ProductDetailDTO;
import com.sky.common.api.result.Result;
import com.sky.product.service.ProductCatalogService;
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

    private final ProductCatalogService productCatalogService;

    /**
     * 构造方法注入。
     *
     * @param productCatalogService 商品目录服务
     */
    public ProductInnerController(ProductCatalogService productCatalogService) {
        this.productCatalogService = productCatalogService;
    }

    /**
     * 根据商品ID查询商品基础信息。
     *
     * @param id 商品ID
     * @return 商品信息
     */
    @GetMapping("/{id}")
    public Result<ProductDTO> getById(@PathVariable("id") Long id) {
        ProductDTO productDTO = productCatalogService.getById(id);
        return Result.success(productDTO);
    }

    /**
     * 根据菜品ID查询商品基础信息。
     *
     * @param id 菜品ID
     * @return 商品信息
     */
    @GetMapping("/dish/{id}")
    public Result<ProductDetailDTO> getDishById(@PathVariable("id") Long id) {
        ProductDetailDTO productDTO = productCatalogService.getDishById(id);
        return Result.success(productDTO);
    }

    /**
     * 根据套餐ID查询商品基础信息。
     *
     * @param id 套餐ID
     * @return 商品信息
     */
    @GetMapping("/setmeal/{id}")
    public Result<ProductDetailDTO> getSetmealById(@PathVariable("id") Long id) {
        ProductDetailDTO productDTO = productCatalogService.getSetmealById(id);
        return Result.success(productDTO);
    }
}
