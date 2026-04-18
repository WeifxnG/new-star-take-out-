package com.sky.order.mapper;

import com.sky.entity.OrderDetail;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 订单明细数据访问接口。
 */
@Mapper
public interface OrderDetailMapper {

    /**
     * 批量插入订单明细。
     *
     * @param orderDetailList 明细列表
     */
    void insertBatch(List<OrderDetail> orderDetailList);

    /**
     * 根据订单ID查询明细。
     *
     * @param orderId 订单ID
     * @return 明细列表
     */
    @Select("select * from order_detail where order_id = #{orderId}")
    List<OrderDetail> listByOrderId(Long orderId);
}
