package com.sky.user.service;

import com.sky.entity.AddressBook;

import java.util.List;

/**
 * 地址簿业务接口。
 */
public interface AddressBookService {

    /**
     * 条件查询地址簿。
     *
     * @param addressBook 查询条件
     * @return 地址列表
     */
    List<AddressBook> list(AddressBook addressBook);

    /**
     * 新增地址。
     *
     * @param addressBook 地址对象
     */
    void save(AddressBook addressBook);

    /**
     * 根据主键查询地址。
     *
     * @param id 地址 ID
     * @return 地址对象
     */
    AddressBook getById(Long id);

    /**
     * 更新地址。
     *
     * @param addressBook 地址对象
     */
    void update(AddressBook addressBook);

    /**
     * 设置默认地址。
     *
     * @param addressBook 地址对象
     */
    void setDefault(AddressBook addressBook);

    /**
     * 根据主键删除地址。
     *
     * @param id 地址 ID
     */
    void deleteById(Long id);
}
