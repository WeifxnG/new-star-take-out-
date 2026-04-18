package com.sky.user.controller.user;

import com.sky.common.api.result.Result;
import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.user.service.AddressBookService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * C 端地址簿接口。
 */
@RestController
@RequestMapping("/user/addressBook")
public class AddressBookController {

    private final AddressBookService addressBookService;

    /**
     * 构造方法注入。
     *
     * @param addressBookService 地址簿业务接口
     */
    public AddressBookController(AddressBookService addressBookService) {
        this.addressBookService = addressBookService;
    }

    /**
     * 查询当前登录用户的所有地址。
     *
     * @return 地址列表
     */
    @GetMapping("/list")
    public Result<List<AddressBook>> list() {
        AddressBook addressBook = new AddressBook();
        addressBook.setUserId(BaseContext.getCurrentId());
        List<AddressBook> list = addressBookService.list(addressBook);
        return Result.success(list);
    }

    /**
     * 新增地址。
     *
     * @param addressBook 地址对象
     * @return 统一返回体
     */
    @PostMapping
    public Result<Void> save(@RequestBody AddressBook addressBook) {
        addressBookService.save(addressBook);
        return Result.success();
    }

    /**
     * 根据主键查询地址。
     *
     * @param id 地址 ID
     * @return 地址对象
     */
    @GetMapping("/{id}")
    public Result<AddressBook> getById(@PathVariable Long id) {
        AddressBook addressBook = addressBookService.getById(id);
        return Result.success(addressBook);
    }

    /**
     * 根据主键更新地址。
     *
     * @param addressBook 地址对象
     * @return 统一返回体
     */
    @PutMapping
    public Result<Void> update(@RequestBody AddressBook addressBook) {
        addressBookService.update(addressBook);
        return Result.success();
    }

    /**
     * 设置默认地址。
     *
     * @param addressBook 地址对象
     * @return 统一返回体
     */
    @PutMapping("/default")
    public Result<Void> setDefault(@RequestBody AddressBook addressBook) {
        addressBookService.setDefault(addressBook);
        return Result.success();
    }

    /**
     * 根据主键删除地址。
     *
     * @param id 地址 ID
     * @return 统一返回体
     */
    @DeleteMapping
    public Result<Void> deleteById(Long id) {
        addressBookService.deleteById(id);
        return Result.success();
    }

    /**
     * 查询当前用户默认地址。
     *
     * @return 默认地址
     */
    @GetMapping("default")
    public Result<AddressBook> getDefault() {
        AddressBook addressBook = new AddressBook();
        addressBook.setIsDefault(1);
        addressBook.setUserId(BaseContext.getCurrentId());
        List<AddressBook> list = addressBookService.list(addressBook);

        if (list != null && list.size() == 1) {
            return Result.success(list.get(0));
        }
        return Result.error("没有查询到默认地址");
    }
}
