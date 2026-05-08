package com.sky.order.service.impl;

import com.sky.common.api.client.ProductFeignClient;
import com.sky.common.api.client.SkyServerNotifyFeignClient;
import com.sky.common.api.client.UserInnerFeignClient;
import com.sky.common.api.dto.ProductDetailDTO;
import com.sky.common.api.dto.ShoppingCartItemDTO;
import com.sky.common.api.result.Result;
import com.sky.constant.MessageConstant;
import com.sky.entity.Orders;
import com.sky.exception.OrderBusinessException;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.order.mapper.OrderDetailMapper;
import com.sky.order.mapper.OrderMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 订单服务下单前购物车可售性校验测试。
 */
class OrderServiceImplTest {

    private OrderMapper orderMapper;
    private OrderDetailMapper orderDetailMapper;
    private UserInnerFeignClient userInnerFeignClient;
    private ProductFeignClient productFeignClient;
    private SkyServerNotifyFeignClient skyServerNotifyFeignClient;
    private StringRedisTemplate stringRedisTemplate;
    private ValueOperations<String, String> valueOperations;
    private OrderServiceImpl orderService;

    /**
     * 初始化被测对象与依赖桩。
     */
    @BeforeEach
    void setUp() {
        orderMapper = mock(OrderMapper.class);
        orderDetailMapper = mock(OrderDetailMapper.class);
        userInnerFeignClient = mock(UserInnerFeignClient.class);
        productFeignClient = mock(ProductFeignClient.class);
        skyServerNotifyFeignClient = mock(SkyServerNotifyFeignClient.class);
        stringRedisTemplate = mock(StringRedisTemplate.class);
        valueOperations = mock(ValueOperations.class);
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        orderService = new OrderServiceImpl(
                orderMapper,
                orderDetailMapper,
                userInnerFeignClient,
                productFeignClient,
            skyServerNotifyFeignClient,
            stringRedisTemplate
        );
    }

    /**
     * 购物车存在下架商品时，应先清理购物车再阻断下单。
     */
    @Test
    void validateShoppingCartAvailabilityShouldRemoveInvalidItemsAndThrowWhenContainsUnavailableProducts() {
        ShoppingCartItemDTO unavailableDish = new ShoppingCartItemDTO(
                1001L,
                null,
                "微辣",
                1,
                new BigDecimal("18.00"),
                "宫保鸡丁",
                "img"
        );
        when(productFeignClient.getDishById(1001L)).thenReturn(Result.success(null));
        when(userInnerFeignClient.removeInvalidItems(anyList())).thenReturn(Result.success());

        ShoppingCartBusinessException exception = assertThrows(
                ShoppingCartBusinessException.class,
                () -> ReflectionTestUtils.invokeMethod(orderService, "validateShoppingCartAvailability", List.of(unavailableDish))
        );

        assertEquals(MessageConstant.SHOPPING_CART_CONTAINS_UNAVAILABLE_ITEMS, exception.getMessage());
        verify(userInnerFeignClient).removeInvalidItems(anyList());
    }

    /**
     * 购物车商品全部可售时，不应触发清理。
     */
    @Test
    void validateShoppingCartAvailabilityShouldPassWhenAllProductsAvailable() {
        ShoppingCartItemDTO availableDish = new ShoppingCartItemDTO(
                1002L,
                null,
                "不辣",
                2,
                new BigDecimal("28.00"),
                "鱼香肉丝",
                "img"
        );
        ProductDetailDTO productDetailDTO = new ProductDetailDTO(1002L, "鱼香肉丝", new BigDecimal("28.00"), "img");
        when(productFeignClient.getDishById(1002L)).thenReturn(Result.success(productDetailDTO));

        assertDoesNotThrow(() -> ReflectionTestUtils.invokeMethod(orderService, "validateShoppingCartAvailability", List.of(availableDish)));
        verify(userInnerFeignClient, never()).removeInvalidItems(anyList());
    }

    /**
     * 10分钟内重复催单应被拒绝。
     */
    @Test
    void reminderShouldRejectWhenTriggeredWithinCooldownWindow() {
        Orders order = Orders.builder().id(1L).number("202604210001").status(Orders.TO_BE_CONFIRMED).build();
        when(orderMapper.getById(1L)).thenReturn(order);
        when(valueOperations.setIfAbsent("order:reminder:1", "1", 1, TimeUnit.MINUTES)).thenReturn(false);

        OrderBusinessException exception = assertThrows(OrderBusinessException.class, () -> orderService.reminder(1L));

        assertEquals(MessageConstant.ORDER_REMINDER_TOO_FREQUENT, exception.getMessage());
        verify(skyServerNotifyFeignClient, never()).pushWebSocket(org.mockito.ArgumentMatchers.any());
    }

    /**
     * 首次催单成功时应推送消息。
     */
    @Test
    void reminderShouldPushWhenFirstReminderInCooldownWindow() {
        Orders order = Orders.builder().id(2L).number("202604210002").status(Orders.TO_BE_CONFIRMED).build();
        when(orderMapper.getById(2L)).thenReturn(order);
        when(valueOperations.setIfAbsent("order:reminder:2", "1", 10, TimeUnit.MINUTES)).thenReturn(true);
        when(skyServerNotifyFeignClient.pushWebSocket(org.mockito.ArgumentMatchers.any())).thenReturn(Result.success());

        assertDoesNotThrow(() -> orderService.reminder(2L));
        verify(skyServerNotifyFeignClient).pushWebSocket(org.mockito.ArgumentMatchers.any());
        verify(stringRedisTemplate, never()).delete(eq("order:reminder:2"));
    }
}
