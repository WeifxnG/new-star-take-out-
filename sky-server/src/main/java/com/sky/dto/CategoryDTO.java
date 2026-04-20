package com.sky.dto;

import java.io.Serializable;
import lombok.Data;

/**
 * 管理端分类新增/修改参数。
 */
@Data
public class CategoryDTO implements Serializable {

    //主键
    private Long id;

    //类型 1 菜品分类 2 套餐分类
    private Integer type;

    //分类名称
    private String name;

    //排序
    private Integer sort;
}