package com.sky.user.service.impl;

import com.sky.common.api.client.ProductFeignClient;
import com.sky.common.api.dto.ShoppingCartItemDTO;
import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;
import com.sky.user.mapper.ShoppingCartMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShoppingCartServiceImplTest {

    @Mock
    private ShoppingCartMapper shoppingCartMapper;

    @Mock
    private ProductFeignClient productFeignClient;

    @InjectMocks
    private ShoppingCartServiceImpl shoppingCartService;

    @AfterEach
    void tearDown() {
        BaseContext.removeCurrentId();
    }

    @Test
    void showShoppingCartForDisplayShouldMergeSameDishWithDifferentFlavors() {
        BaseContext.setCurrentId(1L);
        when(shoppingCartMapper.list(any())).thenReturn(List.of(
                buildDishCart(1L, 100L, "不要", 1, LocalDateTime.of(2026, 4, 21, 17, 0)),
                buildDishCart(2L, 100L, "中辣", 1, LocalDateTime.of(2026, 4, 21, 17, 1)),
                buildDishCart(3L, 101L, null, 1, LocalDateTime.of(2026, 4, 21, 17, 2))
        ));

        List<ShoppingCart> result = shoppingCartService.showShoppingCartForDisplay();

        assertEquals(2, result.size());
        assertEquals(100L, result.get(0).getDishId());
        assertEquals(2, result.get(0).getNumber());
        assertEquals("不要 / 中辣", result.get(0).getDishFlavor());
        assertEquals(101L, result.get(1).getDishId());
        assertEquals(1, result.get(1).getNumber());
        assertNull(result.get(1).getDishFlavor());
    }

    @Test
    void showShoppingCartShouldKeepRawItemsForOrderFlow() {
        BaseContext.setCurrentId(1L);
        List<ShoppingCart> rawItems = List.of(
                buildDishCart(1L, 100L, "不要", 1, LocalDateTime.of(2026, 4, 21, 17, 0)),
                buildDishCart(2L, 100L, "中辣", 1, LocalDateTime.of(2026, 4, 21, 17, 1))
        );
        when(shoppingCartMapper.list(any())).thenReturn(rawItems);

        List<ShoppingCart> result = shoppingCartService.showShoppingCart();

        assertEquals(2, result.size());
        assertEquals("不要", result.get(0).getDishFlavor());
        assertEquals("中辣", result.get(1).getDishFlavor());
    }

    @Test
    void addShoppingCartShouldFallbackToDishOnlyWhenDisplayFlavorDoesNotMatchRawData() {
        BaseContext.setCurrentId(1L);
        ShoppingCartDTO dto = new ShoppingCartDTO();
        dto.setDishId(100L);
        dto.setDishFlavor("不要 / 中辣");

        ShoppingCart older = buildDishCart(11L, 100L, "不要", 1, LocalDateTime.of(2026, 4, 21, 17, 0));
        ShoppingCart latest = buildDishCart(12L, 100L, "中辣", 2, LocalDateTime.of(2026, 4, 21, 17, 2));

        when(shoppingCartMapper.list(any())).thenAnswer(invocation -> {
            ShoppingCart query = invocation.getArgument(0);
            if ("不要 / 中辣".equals(query.getDishFlavor())) {
                return Collections.emptyList();
            }
            if (query.getDishFlavor() == null && Long.valueOf(100L).equals(query.getDishId())) {
                return List.of(older, latest);
            }
            return Collections.emptyList();
        });

        shoppingCartService.addShoppingCart(dto);

        ArgumentCaptor<ShoppingCart> cartCaptor = ArgumentCaptor.forClass(ShoppingCart.class);
        verify(shoppingCartMapper).updateNumberById(cartCaptor.capture());

        ShoppingCart updatedCart = cartCaptor.getValue();
        assertEquals(12L, updatedCart.getId());
        assertEquals(3, updatedCart.getNumber());
        verify(shoppingCartMapper, never()).insert(any());
    }

    @Test
    void subShouldFallbackToDishOnlyWhenDisplayFlavorDoesNotMatchRawData() {
        BaseContext.setCurrentId(1L);
        ShoppingCartDTO dto = new ShoppingCartDTO();
        dto.setDishId(100L);
        dto.setDishFlavor("不要 / 中辣");

        ShoppingCart older = buildDishCart(11L, 100L, "不要", 1, LocalDateTime.of(2026, 4, 21, 17, 0));
        ShoppingCart latest = buildDishCart(12L, 100L, "中辣", 2, LocalDateTime.of(2026, 4, 21, 17, 2));

        when(shoppingCartMapper.list(any())).thenAnswer(invocation -> {
            ShoppingCart query = invocation.getArgument(0);
            if ("不要 / 中辣".equals(query.getDishFlavor())) {
                return Collections.emptyList();
            }
            if (query.getDishFlavor() == null && Long.valueOf(100L).equals(query.getDishId())) {
                return List.of(older, latest);
            }
            return Collections.emptyList();
        });

        shoppingCartService.sub(dto);

        ArgumentCaptor<ShoppingCart> cartCaptor = ArgumentCaptor.forClass(ShoppingCart.class);
        verify(shoppingCartMapper).updateNumberById(cartCaptor.capture());
        verify(shoppingCartMapper, never()).deleteById(anyLong());

        ShoppingCart updatedCart = cartCaptor.getValue();
        assertEquals(12L, updatedCart.getId());
        assertEquals(1, updatedCart.getNumber());
    }

    @Test
    void removeInvalidItemsShouldDeleteOnlyUnavailableProducts() {
        BaseContext.setCurrentId(1L);
        when(shoppingCartMapper.list(any())).thenReturn(List.of(
                buildDishCart(1L, 11L, "微辣", 1, LocalDateTime.of(2026, 4, 21, 18, 0)),
                buildDishCart(2L, 12L, "中辣", 1, LocalDateTime.of(2026, 4, 21, 18, 1)),
                ShoppingCart.builder()
                        .id(3L)
                        .name("商务套餐")
                        .userId(1L)
                        .setmealId(21L)
                        .number(1)
                        .amount(new BigDecimal("38.00"))
                        .image("setmeal.png")
                        .createTime(LocalDateTime.of(2026, 4, 21, 18, 2))
                        .build()
        ));

        ShoppingCartItemDTO invalidDish = new ShoppingCartItemDTO(11L, null, null, 1, new BigDecimal("18.00"), "A", "img");
        ShoppingCartItemDTO invalidSetmeal = new ShoppingCartItemDTO(null, 21L, null, 1, new BigDecimal("38.00"), "B", "img");

        shoppingCartService.removeInvalidItems(List.of(invalidDish, invalidSetmeal));

        verify(shoppingCartMapper).deleteByIds(List.of(1L, 3L));
    }

    @Test
    void removeInvalidItemsShouldIgnoreWhenInputEmpty() {
        assertDoesNotThrow(() -> shoppingCartService.removeInvalidItems(List.of()));
        verify(shoppingCartMapper, never()).list(any());
        verify(shoppingCartMapper, never()).deleteByIds(any());
    }

    private ShoppingCart buildDishCart(Long id, Long dishId, String dishFlavor, Integer number, LocalDateTime createTime) {
        return ShoppingCart.builder()
                .id(id)
                .name("江团鱼2斤")
                .userId(1L)
                .dishId(dishId)
                .dishFlavor(dishFlavor)
                .number(number)
                .amount(new BigDecimal("119.00"))
                .image("test.png")
                .createTime(createTime)
                .build();
    }
}
