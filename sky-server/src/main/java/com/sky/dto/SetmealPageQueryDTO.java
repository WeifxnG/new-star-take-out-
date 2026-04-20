package com.sky.dto;

import java.io.Serializable;
import lombok.Data;

/**
 * 管理端套餐分页查询参数。
 */
@Data
public class SetmealPageQueryDTO implements Serializable {

    private int page;

    private int pageSize;

    private String name;

    //分类id
    private Integer categoryId;

    //状态 0表示禁用 1表示启用
    private Integer status;
}