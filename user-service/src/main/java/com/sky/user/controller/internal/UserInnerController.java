package com.sky.user.controller.internal;

import com.sky.common.api.dto.ShoppingCartItemDTO;
import com.sky.common.api.dto.UserAddressDTO;
import com.sky.common.api.result.Result;
import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.entity.ShoppingCart;
import com.sky.user.service.AddressBookService;
import com.sky.user.service.ShoppingCartService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户服务内部接口控制器。
 */
@RestController
@RequestMapping("/user/inner")
public class UserInnerController {

    private final AddressBookService addressBookService;
    private final ShoppingCartService shoppingCartService;

    /**
     * 构造方法注入。
     *
     * @param addressBookService 地址簿业务接口
     * @param shoppingCartService 购物车业务接口
     */
    public UserInnerController(AddressBookService addressBookService, ShoppingCartService shoppingCartService) {
        this.addressBookService = addressBookService;
        this.shoppingCartService = shoppingCartService;
    }

    /**
     * 查询当前用户指定地址。
     *
     * @param id 地址 ID
     * @return 地址 DTO
     */
    @GetMapping("/addressBook/{id}")
    public Result<UserAddressDTO> getAddressById(@PathVariable("id") Long id) {
        AddressBook addressBook = addressBookService.getById(id);
        Long currentUserId = BaseContext.getCurrentId();
        if (addressBook == null || addressBook.getUserId() == null || !addressBook.getUserId().equals(currentUserId)) {
            return Result.error("地址不存在");
        }
        UserAddressDTO dto = new UserAddressDTO(
                addressBook.getId(),
                addressBook.getConsignee(),
                addressBook.getPhone(),
                addressBook.getCityName(),
                addressBook.getDistrictName(),
                addressBook.getDetail()
        );
        return Result.success(dto);
    }

    /**
     * 查询当前用户购物车。
     *
     * @return 购物车条目列表
     */
    @GetMapping("/shoppingCart/list")
    public Result<List<ShoppingCartItemDTO>> listShoppingCart() {
        List<ShoppingCart> shoppingCartList = shoppingCartService.showShoppingCart();
        List<ShoppingCartItemDTO> items = new ArrayList<>();
        for (ShoppingCart shoppingCart : shoppingCartList) {
            items.add(new ShoppingCartItemDTO(
                    shoppingCart.getDishId(),
                    shoppingCart.getSetmealId(),
                    shoppingCart.getDishFlavor(),
                    shoppingCart.getNumber(),
                    shoppingCart.getAmount(),
                    shoppingCart.getName(),
                    shoppingCart.getImage()
            ));
        }
        return Result.success(items);
    }

    /**
     * 清空当前用户购物车。
     *
     * @return 通用结果
     */
    @DeleteMapping("/shoppingCart/clean")
    public Result<Void> cleanShoppingCart() {
        shoppingCartService.cleanShoppingCart();
        return Result.success();
    }

    /**
     * 批量写入购物车条目。
     *
     * @param items 购物车条目列表
     * @return 通用结果
     */
    @PostMapping("/shoppingCart/repetition")
    public Result<Void> repetition(@RequestBody List<ShoppingCartItemDTO> items) {
        shoppingCartService.insertBatch(items);
        return Result.success();
    }

    /**
     * 删除当前用户购物车中的失效条目。
     *
     * @param items 失效购物车条目列表
     * @return 通用结果
     */
    @PostMapping("/shoppingCart/removeInvalid")
    public Result<Void> removeInvalid(@RequestBody List<ShoppingCartItemDTO> items) {
        shoppingCartService.removeInvalidItems(items);
        return Result.success();
    }
}
