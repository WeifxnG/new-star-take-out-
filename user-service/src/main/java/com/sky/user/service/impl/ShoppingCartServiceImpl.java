package com.sky.user.service.impl;

import com.sky.common.api.client.ProductFeignClient;
import com.sky.common.api.dto.ProductDetailDTO;
import com.sky.common.api.result.Result;
import com.sky.common.api.dto.ShoppingCartItemDTO;
import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.user.mapper.ShoppingCartMapper;
import com.sky.user.service.ShoppingCartService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 购物车业务实现。
 */
@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {

    private final ShoppingCartMapper shoppingCartMapper;
    private final ProductFeignClient productFeignClient;

    /**
     * 构造方法注入。
     *
     * @param shoppingCartMapper 购物车数据访问接口
     * @param productFeignClient 商品服务 Feign 客户端
     */
    public ShoppingCartServiceImpl(ShoppingCartMapper shoppingCartMapper, ProductFeignClient productFeignClient) {
        this.shoppingCartMapper = shoppingCartMapper;
        this.productFeignClient = productFeignClient;
    }

    /**
     * 添加购物车。
     *
     * @param shoppingCartDTO 购物车入参
     */
    @Override
    public void addShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, shoppingCart);
        Long userId = BaseContext.getCurrentId();
        shoppingCart.setUserId(userId);

        List<ShoppingCart> list = shoppingCartMapper.list(shoppingCart);
        if (list != null && !list.isEmpty()) {
            ShoppingCart cart = list.get(0);
            cart.setNumber(cart.getNumber() + 1);
            shoppingCartMapper.updateNumberById(cart);
            return;
        }

        ProductDetailDTO productDTO = resolveProduct(shoppingCartDTO);
        shoppingCart.setName(productDTO.name());
        shoppingCart.setAmount(productDTO.price());
        shoppingCart.setImage(productDTO.image());
        shoppingCart.setNumber(1);
        shoppingCart.setCreateTime(LocalDateTime.now());
        shoppingCartMapper.insert(shoppingCart);
    }

    /**
     * 查看购物车。
     *
     * @return 购物车列表
     */
    @Override
    public List<ShoppingCart> showShoppingCart() {
        Long userId = BaseContext.getCurrentId();
        ShoppingCart shoppingCart = ShoppingCart.builder().userId(userId).build();
        return shoppingCartMapper.list(shoppingCart);
    }

    /**
     * 清空购物车。
     */
    @Override
    public void cleanShoppingCart() {
        Long userId = BaseContext.getCurrentId();
        shoppingCartMapper.deleteByUserId(userId);
    }

    /**
     * 删除购物车中的一个商品。
     *
     * @param shoppingCartDTO 购物车入参
     */
    @Override
    public void sub(ShoppingCartDTO shoppingCartDTO) {
        Long userId = BaseContext.getCurrentId();

        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, shoppingCart);
        shoppingCart.setUserId(userId);
        List<ShoppingCart> list = shoppingCartMapper.list(shoppingCart);

        if (list != null && !list.isEmpty()) {
            ShoppingCart current = list.get(0);
            Integer number = current.getNumber();
            if (number == 1) {
                shoppingCartMapper.deleteById(current.getId());
            } else {
                current.setNumber(number - 1);
                shoppingCartMapper.updateNumberById(current);
            }
        }
    }

    /**
     * 批量新增购物车条目。
     *
     * @param items 购物车条目列表
     */
    @Override
    public void insertBatch(List<ShoppingCartItemDTO> items) {
        if (items == null || items.isEmpty()) {
            return;
        }

        Long userId = BaseContext.getCurrentId();
        LocalDateTime now = LocalDateTime.now();
        List<ShoppingCart> shoppingCartList = new ArrayList<>();
        for (ShoppingCartItemDTO item : items) {
            ShoppingCart shoppingCart = ShoppingCart.builder()
                    .userId(userId)
                    .dishId(item.dishId())
                    .setmealId(item.setmealId())
                    .dishFlavor(item.dishFlavor())
                    .number(item.number())
                    .amount(item.amount())
                    .name(item.name())
                    .image(item.image())
                    .createTime(now)
                    .build();
            shoppingCartList.add(shoppingCart);
        }
        shoppingCartMapper.insertBatch(shoppingCartList);
    }

    /**
     * 根据购物车入参解析菜品或套餐基础信息。
     *
     * @param shoppingCartDTO 购物车入参
     * @return 商品信息
     */
    private ProductDetailDTO resolveProduct(ShoppingCartDTO shoppingCartDTO) {
        if (shoppingCartDTO.getDishId() != null) {
            Result<ProductDetailDTO> result = productFeignClient.getDishById(shoppingCartDTO.getDishId());
            if (result != null && Integer.valueOf(1).equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
            throw new ShoppingCartBusinessException("菜品不存在或已停售");
        }

        if (shoppingCartDTO.getSetmealId() != null) {
            Result<ProductDetailDTO> result = productFeignClient.getSetmealById(shoppingCartDTO.getSetmealId());
            if (result != null && Integer.valueOf(1).equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
            throw new ShoppingCartBusinessException("套餐不存在或已停售");
        }

        throw new ShoppingCartBusinessException("购物车商品参数非法");
    }
}
