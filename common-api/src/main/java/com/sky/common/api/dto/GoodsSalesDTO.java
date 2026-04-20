package com.sky.common.api.dto;

import java.io.Serializable;

/**
 * 商品销量统计对象。
 */
public class GoodsSalesDTO implements Serializable {

    private String name;

    private Integer number;

    public GoodsSalesDTO() {
    }

    public GoodsSalesDTO(String name, Integer number) {
        this.name = name;
        this.number = number;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }
}
