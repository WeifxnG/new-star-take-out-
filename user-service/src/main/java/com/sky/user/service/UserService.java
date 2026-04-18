package com.sky.user.service;

import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;

/**
 * 用户业务接口。
 */
public interface UserService {

    /**
     * 微信登录。
     *
     * @param userLoginDTO 登录参数
     * @return 用户对象
     */
    User wxLogin(UserLoginDTO userLoginDTO);
}
