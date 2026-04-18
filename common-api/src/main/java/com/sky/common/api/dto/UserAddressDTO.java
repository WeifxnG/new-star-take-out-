package com.sky.common.api.dto;

import java.io.Serializable;

/**
 * 用户地址跨服务传输对象。
 *
 * @param id 地址 ID
 * @param consignee 收货人
 * @param phone 手机号
 * @param cityName 市名称
 * @param districtName 区名称
 * @param detail 详细地址
 */
public record UserAddressDTO(
        Long id,
        String consignee,
        String phone,
        String cityName,
        String districtName,
        String detail
) implements Serializable {
}
