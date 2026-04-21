package com.sky.user.service.impl;

import com.sky.common.api.client.ProductFeignClient;
import com.sky.common.api.dto.ProductDetailDTO;
import com.sky.common.api.dto.ShoppingCartItemDTO;
import com.sky.common.api.result.Result;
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
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {

    private final ShoppingCartMapper shoppingCartMapper;
    private final ProductFeignClient productFeignClient;

    public ShoppingCartServiceImpl(ShoppingCartMapper shoppingCartMapper, ProductFeignClient productFeignClient) {
        this.shoppingCartMapper = shoppingCartMapper;
        this.productFeignClient = productFeignClient;
    }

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

        if (isMergedFlavorForDisplay(shoppingCartDTO.getDishFlavor())) {
            shoppingCart.setDishFlavor(null);
            list = shoppingCartMapper.list(shoppingCart);
            if (list != null && !list.isEmpty()) {
                ShoppingCart cart = pickLatestCart(list);
                cart.setNumber(cart.getNumber() + 1);
                shoppingCartMapper.updateNumberById(cart);
                return;
            }
        }

        ProductDetailDTO productDTO = resolveProduct(shoppingCartDTO);
        shoppingCart.setName(productDTO.name());
        shoppingCart.setAmount(productDTO.price());
        shoppingCart.setImage(productDTO.image());
        shoppingCart.setNumber(1);
        shoppingCart.setCreateTime(LocalDateTime.now());
        shoppingCartMapper.insert(shoppingCart);
    }

    @Override
    public List<ShoppingCart> showShoppingCart() {
        return listCurrentUserShoppingCart();
    }

    @Override
    public List<ShoppingCart> showShoppingCartForDisplay() {
        List<ShoppingCart> shoppingCartList = listCurrentUserShoppingCart();
        Map<String, ShoppingCart> aggregatedMap = new LinkedHashMap<>();
        for (ShoppingCart shoppingCart : shoppingCartList) {
            String productKey = buildProductKey(shoppingCart);
            ShoppingCart merged = aggregatedMap.get(productKey);
            if (merged == null) {
                aggregatedMap.put(productKey, copyCart(shoppingCart));
                continue;
            }

            merged.setNumber(merged.getNumber() + shoppingCart.getNumber());
            merged.setDishFlavor(mergeDishFlavor(merged.getDishFlavor(), shoppingCart.getDishFlavor()));
        }
        return new ArrayList<>(aggregatedMap.values());
    }

    @Override
    public void cleanShoppingCart() {
        Long userId = BaseContext.getCurrentId();
        shoppingCartMapper.deleteByUserId(userId);
    }

    @Override
    public void sub(ShoppingCartDTO shoppingCartDTO) {
        Long userId = BaseContext.getCurrentId();

        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, shoppingCart);
        shoppingCart.setUserId(userId);

        List<ShoppingCart> list = shoppingCartMapper.list(shoppingCart);
        if ((list == null || list.isEmpty()) && shoppingCartDTO.getDishFlavor() != null) {
            shoppingCart.setDishFlavor(null);
            list = shoppingCartMapper.list(shoppingCart);
        }

        if (list != null && !list.isEmpty()) {
            ShoppingCart current = pickLatestCart(list);
            Integer number = current.getNumber();
            if (number == 1) {
                shoppingCartMapper.deleteById(current.getId());
            } else {
                current.setNumber(number - 1);
                shoppingCartMapper.updateNumberById(current);
            }
        }
    }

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
     * 删除当前用户购物车中的失效商品。
     *
     * @param items 失效条目列表
     */
    @Override
    public void removeInvalidItems(List<ShoppingCartItemDTO> items) {
        if (items == null || items.isEmpty()) {
            return;
        }

        Set<Long> invalidDishIds = new HashSet<>();
        Set<Long> invalidSetmealIds = new HashSet<>();
        for (ShoppingCartItemDTO item : items) {
            if (item == null) {
                continue;
            }
            if (item.dishId() != null) {
                invalidDishIds.add(item.dishId());
            }
            if (item.setmealId() != null) {
                invalidSetmealIds.add(item.setmealId());
            }
        }

        if (invalidDishIds.isEmpty() && invalidSetmealIds.isEmpty()) {
            return;
        }

        List<ShoppingCart> shoppingCartList = listCurrentUserShoppingCart();
        List<Long> invalidCartIds = new ArrayList<>();
        for (ShoppingCart shoppingCart : shoppingCartList) {
            if (shoppingCart == null || shoppingCart.getId() == null) {
                continue;
            }
            if ((shoppingCart.getDishId() != null && invalidDishIds.contains(shoppingCart.getDishId()))
                    || (shoppingCart.getSetmealId() != null && invalidSetmealIds.contains(shoppingCart.getSetmealId()))) {
                invalidCartIds.add(shoppingCart.getId());
            }
        }

        if (!invalidCartIds.isEmpty()) {
            shoppingCartMapper.deleteByIds(invalidCartIds);
        }
    }

    private ProductDetailDTO resolveProduct(ShoppingCartDTO shoppingCartDTO) {
        if (shoppingCartDTO.getDishId() != null) {
            Result<ProductDetailDTO> result = productFeignClient.getDishById(shoppingCartDTO.getDishId());
            if (result != null && Integer.valueOf(1).equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
            throw new ShoppingCartBusinessException("\u83dc\u54c1\u4e0d\u5b58\u5728\u6216\u5df2\u505c\u552e");
        }

        if (shoppingCartDTO.getSetmealId() != null) {
            Result<ProductDetailDTO> result = productFeignClient.getSetmealById(shoppingCartDTO.getSetmealId());
            if (result != null && Integer.valueOf(1).equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
            throw new ShoppingCartBusinessException("\u5957\u9910\u4e0d\u5b58\u5728\u6216\u5df2\u505c\u552e");
        }

        throw new ShoppingCartBusinessException("\u8d2d\u7269\u8f66\u5546\u54c1\u53c2\u6570\u975e\u6cd5");
    }

    private List<ShoppingCart> listCurrentUserShoppingCart() {
        Long userId = BaseContext.getCurrentId();
        ShoppingCart shoppingCart = ShoppingCart.builder().userId(userId).build();
        return shoppingCartMapper.list(shoppingCart);
    }

    private String buildProductKey(ShoppingCart shoppingCart) {
        if (shoppingCart.getDishId() != null) {
            return "dish:" + shoppingCart.getDishId();
        }
        return "setmeal:" + shoppingCart.getSetmealId();
    }

    private ShoppingCart copyCart(ShoppingCart shoppingCart) {
        return ShoppingCart.builder()
                .id(shoppingCart.getId())
                .name(shoppingCart.getName())
                .userId(shoppingCart.getUserId())
                .dishId(shoppingCart.getDishId())
                .setmealId(shoppingCart.getSetmealId())
                .dishFlavor(shoppingCart.getDishFlavor())
                .number(shoppingCart.getNumber())
                .amount(shoppingCart.getAmount())
                .image(shoppingCart.getImage())
                .createTime(shoppingCart.getCreateTime())
                .build();
    }

    private String mergeDishFlavor(String currentFlavor, String incomingFlavor) {
        Set<String> uniqueFlavors = new LinkedHashSet<>();
        addFlavor(uniqueFlavors, currentFlavor);
        addFlavor(uniqueFlavors, incomingFlavor);
        if (uniqueFlavors.isEmpty()) {
            return null;
        }
        if (uniqueFlavors.size() == 1) {
            return uniqueFlavors.iterator().next();
        }
        return String.join(" / ", uniqueFlavors);
    }

    private void addFlavor(Set<String> uniqueFlavors, String dishFlavor) {
        if (dishFlavor == null) {
            return;
        }
        String normalizedFlavor = dishFlavor.trim();
        if (!normalizedFlavor.isEmpty()) {
            uniqueFlavors.add(normalizedFlavor);
        }
    }

    private boolean isMergedFlavorForDisplay(String dishFlavor) {
        return dishFlavor != null && dishFlavor.contains(" / ");
    }

    private ShoppingCart pickLatestCart(List<ShoppingCart> shoppingCartList) {
        return shoppingCartList.stream()
                .filter(Objects::nonNull)
                .max(Comparator
                        .comparing(ShoppingCart::getCreateTime, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(ShoppingCart::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .orElseThrow(() -> new ShoppingCartBusinessException("\u8d2d\u7269\u8f66\u6570\u636e\u4e0d\u5b58\u5728"));
    }
}
