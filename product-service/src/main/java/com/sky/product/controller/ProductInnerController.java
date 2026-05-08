package com.sky.product.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.sky.common.api.dto.ProductDTO;
import com.sky.common.api.dto.ProductDetailDTO;
import com.sky.common.api.result.Result;
import com.sky.product.service.ProductCatalogService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    @SentinelResource(value = "product-inner-get-by-id", blockHandler = "getByIdBlockHandler")
    public ResponseEntity<Result<ProductDTO>> getById(@PathVariable("id") Long id) {
        ProductDTO productDTO = productCatalogService.getById(id);
        return ResponseEntity.ok(Result.success(productDTO));
    }

    /**
     * 商品基础信息内部接口限流兜底。
     *
     * @param id 商品ID
     * @param ex Sentinel 阻断异常
     * @return 限流响应
     */
    public ResponseEntity<Result<ProductDTO>> getByIdBlockHandler(Long id, BlockException ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(Result.error("商品服务繁忙，请稍后重试"));
    }

    /**
     * 根据菜品ID查询商品基础信息。
     *
     * @param id 菜品ID
     * @return 商品信息
     */
    @GetMapping("/dish/{id}")
    @SentinelResource(value = "product-inner-get-dish-by-id", blockHandler = "getDishByIdBlockHandler")
    public ResponseEntity<Result<ProductDetailDTO>> getDishById(@PathVariable("id") Long id) {
        ProductDetailDTO productDTO = productCatalogService.getDishById(id);
        return ResponseEntity.ok(Result.success(productDTO));
    }

    /**
     * 菜品信息内部接口限流兜底。
     *
     * @param id 菜品ID
     * @param ex Sentinel 阻断异常
     * @return 限流响应
     */
    public ResponseEntity<Result<ProductDetailDTO>> getDishByIdBlockHandler(Long id, BlockException ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(Result.error("菜品服务繁忙，请稍后重试"));
    }

    /**
     * 根据套餐ID查询商品基础信息。
     *
     * @param id 套餐ID
     * @return 商品信息
     */
    @GetMapping("/setmeal/{id}")
    @SentinelResource(value = "product-inner-get-setmeal-by-id", blockHandler = "getSetmealByIdBlockHandler")
    public ResponseEntity<Result<ProductDetailDTO>> getSetmealById(@PathVariable("id") Long id) {
        ProductDetailDTO productDTO = productCatalogService.getSetmealById(id);
        return ResponseEntity.ok(Result.success(productDTO));
    }

    /**
     * 套餐信息内部接口限流兜底。
     *
     * @param id 套餐ID
     * @param ex Sentinel 阻断异常
     * @return 限流响应
     */
    public ResponseEntity<Result<ProductDetailDTO>> getSetmealByIdBlockHandler(Long id, BlockException ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(Result.error("套餐服务繁忙，请稍后重试"));
    }
}
