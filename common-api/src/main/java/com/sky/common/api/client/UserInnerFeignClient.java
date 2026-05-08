package com.sky.common.api.client;

import com.sky.common.api.dto.ShoppingCartItemDTO;
import com.sky.common.api.dto.UserAddressDTO;
import com.sky.common.api.fallback.UserInnerFeignClientFallbackFactory;
import com.sky.common.api.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 用户服务内部调用客户端。
 */
@FeignClient(
        name = "user-service",
        contextId = "userInnerFeignClient",
        fallbackFactory = UserInnerFeignClientFallbackFactory.class
)
public interface UserInnerFeignClient {

    /**
     * 根据地址 ID 查询当前用户地址信息。
     *
     * @param id 地址 ID
     * @return 地址信息
     */
    @GetMapping("/user/inner/addressBook/{id}")
    Result<UserAddressDTO> getAddressById(@PathVariable("id") Long id);

    /**
     * 查询当前用户购物车列表。
     *
     * @return 购物车条目列表
     */
    @GetMapping("/user/inner/shoppingCart/list")
    Result<List<ShoppingCartItemDTO>> listShoppingCart();

    /**
     * 清空当前用户购物车。
     *
     * @return 通用结果
     */
    @DeleteMapping("/user/inner/shoppingCart/clean")
    Result<Void> cleanShoppingCart();

    /**
     * 批量新增购物车条目。
     *
     * @param items 购物车条目列表
     * @return 通用结果
     */
    @PostMapping("/user/inner/shoppingCart/repetition")
    Result<Void> repetition(@RequestBody List<ShoppingCartItemDTO> items);

    /**
     * 删除当前用户购物车中的失效商品条目。
     *
     * @param items 失效购物车条目
     * @return 通用结果
     */
    @PostMapping("/user/inner/shoppingCart/removeInvalid")
    Result<Void> removeInvalidItems(@RequestBody List<ShoppingCartItemDTO> items);
}
