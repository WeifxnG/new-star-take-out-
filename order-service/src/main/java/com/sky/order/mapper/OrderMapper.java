package com.sky.order.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.GoodsSalesDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 订单数据访问接口。
 */
@Mapper
public interface OrderMapper {

    /**
     * 插入订单。
     *
     * @param orders 订单实体
     */
    void insert(Orders orders);

    /**
     * 根据订单号查询订单。
     *
     * @param orderNumber 订单号
     * @return 订单实体
     */
    @Select("select * from orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

    /**
     * 根据主键查询订单。
     *
     * @param id 订单ID
     * @return 订单实体
     */
    @Select("select * from orders where id = #{id}")
    Orders getById(Long id);

    /**
     * 更新订单。
     *
     * @param orders 订单实体
     */
    void update(Orders orders);

    /**
     * 更新订单状态与支付状态。
     *
     * @param orderStatus 订单状态
     * @param orderPaidStatus 支付状态
     * @param checkoutTime 结账时间
     * @param orderNumber 订单号
     */
    @Update("update orders set status = #{orderStatus}, pay_status = #{orderPaidStatus}, checkout_time = #{checkoutTime} where number = #{orderNumber}")
    void updateStatus(Integer orderStatus, Integer orderPaidStatus, LocalDateTime checkoutTime, String orderNumber);

    /**
     * 条件分页查询订单。
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    Page<Orders> pageQuery(OrdersPageQueryDTO queryDTO);

    /**
     * 根据状态统计订单数。
     *
     * @param status 订单状态
     * @return 订单数
     */
    @Select("select count(id) from orders where status = #{status}")
    Integer countStatus(Integer status);

    /**
     * 根据状态与下单时间查询订单。
     *
     * @param status 订单状态
     * @param time 截止时间
     * @return 订单列表
     */
    @Select("select * from orders where status = #{status} and order_time < #{time}")
    List<Orders> getByStatusAndOrderTimeLT(Integer status, LocalDateTime time);

    /**
     * 按条件汇总订单金额。
     *
     * @param map 条件参数
     * @return 营业额
     */
    Double sumByMap(Map<String, Object> map);

    /**
     * 按条件统计订单数量。
     *
     * @param map 条件参数
     * @return 订单数
     */
    Integer countByMap(Map<String, Object> map);

    /**
     * 查询销量 TOP10。
     *
     * @param map 条件参数
     * @return 销量列表
     */
    List<GoodsSalesDTO> getSalesTop10(Map<String, Object> map);
}
