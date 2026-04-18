package com.sky.user.mapper;

import com.sky.entity.AddressBook;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 地址簿数据访问接口。
 */
@Mapper
public interface AddressBookMapper {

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
    @Insert("insert into address_book" +
            " (user_id, consignee, phone, sex, province_code, province_name, city_code, city_name, district_code," +
            " district_name, detail, label, is_default)" +
            " values (#{userId}, #{consignee}, #{phone}, #{sex}, #{provinceCode}, #{provinceName}, #{cityCode}, #{cityName}," +
            " #{districtCode}, #{districtName}, #{detail}, #{label}, #{isDefault})")
    void insert(AddressBook addressBook);

    /**
     * 根据主键查询地址。
     *
     * @param id 地址 ID
     * @return 地址对象
     */
    @Select("select * from address_book where id = #{id}")
    AddressBook getById(Long id);

    /**
     * 更新地址。
     *
     * @param addressBook 地址对象
     */
    void update(AddressBook addressBook);

    /**
     * 按用户 ID 批量更新默认状态。
     *
     * @param addressBook 地址对象
     */
    @Update("update address_book set is_default = #{isDefault} where user_id = #{userId}")
    void updateIsDefaultByUserId(AddressBook addressBook);

    /**
     * 根据主键删除地址。
     *
     * @param id 地址 ID
     */
    @Delete("delete from address_book where id = #{id}")
    void deleteById(Long id);
}
