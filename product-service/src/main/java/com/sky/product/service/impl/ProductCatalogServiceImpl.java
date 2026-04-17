package com.sky.product.service.impl;

import com.sky.common.api.dto.ProductDTO;
import com.sky.product.service.ProductCatalogService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 商品目录服务实现。
 *
 * <p>阶段7使用内存数据模拟最小业务链路。</p>
 */
@Service
public class ProductCatalogServiceImpl implements ProductCatalogService {

    /**
     * 模拟商品列表。
     */
    private static final List<ProductDTO> MOCK_PRODUCTS = List.of(
            new ProductDTO(1001L, "宫保鸡丁", BigDecimal.valueOf(20.9), 100),
            new ProductDTO(1002L, "鱼香肉丝", BigDecimal.valueOf(22.9), 80),
            new ProductDTO(1003L, "麻婆豆腐", BigDecimal.valueOf(16.9), 120)
    );

    /**
     * 按商品ID查询商品。
     *
     * @param id 商品ID
     * @return 商品信息
     */
    @Override
    public ProductDTO getById(Long id) {
        return MOCK_PRODUCTS.stream()
                .filter(product -> product.id() != null && product.id().equals(id))
                .findFirst()
                .orElseGet(() -> new ProductDTO(id, "商品-" + id, BigDecimal.valueOf(19.9), 50));
    }

    /**
     * 查询商品列表（简化版）。
     *
     * @return 商品列表
     */
    @Override
    public List<ProductDTO> listProducts() {
        return MOCK_PRODUCTS;
    }
}
