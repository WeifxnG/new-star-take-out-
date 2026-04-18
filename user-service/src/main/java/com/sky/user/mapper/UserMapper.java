package com.sky.user.mapper;

import com.sky.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

/**
 * 用户数据访问接口。
 */
@Mapper
public interface UserMapper {

    /**
     * 根据 openid 查询用户。
     *
     * @param openid 微信 openid
     * @return 用户对象
     */
    @Select("select * from user where openid = #{openid}")
    User getByOpenid(String openid);

    /**
     * 新增用户。
     *
     * @param user 用户对象
     */
    void insert(User user);

    /**
     * 根据主键查询用户。
     *
     * @param userId 用户 ID
     * @return 用户对象
     */
    @Select("select * from user where id = #{userId}")
    User getById(Long userId);

    /**
     * 按条件统计用户数量。
     *
     * @param map 查询条件
     * @return 用户数
     */
    Integer countByMap(Map<String, Object> map);
}
