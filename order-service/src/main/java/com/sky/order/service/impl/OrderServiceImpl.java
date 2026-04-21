package com.sky.order.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sky.common.api.client.ProductFeignClient;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.common.api.client.SkyServerNotifyFeignClient;
import com.sky.common.api.client.UserInnerFeignClient;
import com.sky.common.api.dto.ProductDetailDTO;
import com.sky.common.api.dto.ShoppingCartItemDTO;
import com.sky.common.api.dto.UserAddressDTO;
import com.sky.common.api.dto.WebSocketPushDTO;
import com.sky.common.api.result.Result;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.OrderBusinessException;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.order.mapper.OrderDetailMapper;
import com.sky.order.mapper.OrderMapper;
import com.sky.result.PageResult;
import com.sky.order.service.OrderService;
import com.sky.utils.HttpClientUtil;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 订单服务实现。
 */
@Service
public class OrderServiceImpl implements OrderService {

    private static final String REMINDER_KEY_PREFIX = "order:reminder:";
    private static final long REMINDER_COOLDOWN_MINUTES = 1;

    private final OrderMapper orderMapper;
    private final OrderDetailMapper orderDetailMapper;
    private final UserInnerFeignClient userInnerFeignClient;
    private final ProductFeignClient productFeignClient;
    private final SkyServerNotifyFeignClient skyServerNotifyFeignClient;
    private final StringRedisTemplate stringRedisTemplate;

    @Value("${sky.shop.address}")
    private String shopAddress;

    @Value("${sky.baidu.ak}")
    private String ak;

    /**
     * 构造方法注入。
     *
     * @param orderMapper 订单数据访问接口
     * @param orderDetailMapper 订单明细数据访问接口
     * @param userInnerFeignClient 用户服务内部 Feign 客户端
     * @param productFeignClient 商品服务内部 Feign 客户端
     * @param skyServerNotifyFeignClient sky-server 内部通知 Feign 客户端
     * @param stringRedisTemplate Redis 字符串模板
     */
    public OrderServiceImpl(OrderMapper orderMapper,
                            OrderDetailMapper orderDetailMapper,
                            UserInnerFeignClient userInnerFeignClient,
                            ProductFeignClient productFeignClient,
                            SkyServerNotifyFeignClient skyServerNotifyFeignClient,
                            StringRedisTemplate stringRedisTemplate) {
        this.orderMapper = orderMapper;
        this.orderDetailMapper = orderDetailMapper;
        this.userInnerFeignClient = userInnerFeignClient;
        this.productFeignClient = productFeignClient;
        this.skyServerNotifyFeignClient = skyServerNotifyFeignClient;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    /**
     * 用户下单。
     *
     * @param ordersSubmitDTO 下单参数
     * @return 下单结果
     */
    @Override
    @Transactional
    public OrderSubmitVO submitOrder(OrdersSubmitDTO ordersSubmitDTO) {
        Result<UserAddressDTO> addressResult = userInnerFeignClient.getAddressById(ordersSubmitDTO.getAddressBookId());
        if (addressResult == null || addressResult.getCode() == null
                || addressResult.getCode() != 1 || addressResult.getData() == null) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }
        UserAddressDTO address = addressResult.getData();
        checkOutOfRange(address.cityName() + address.districtName() + address.detail());

        Result<List<ShoppingCartItemDTO>> shoppingCartResult = userInnerFeignClient.listShoppingCart();
        if (shoppingCartResult == null || shoppingCartResult.getCode() == null
                || shoppingCartResult.getCode() != 1 || shoppingCartResult.getData() == null) {
            throw new ShoppingCartBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }
        List<ShoppingCartItemDTO> shoppingCartList = shoppingCartResult.getData();
        if (shoppingCartList == null || shoppingCartList.isEmpty()) {
            throw new ShoppingCartBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }
        validateShoppingCartAvailability(shoppingCartList);

        Long userId = BaseContext.getCurrentId();
        Orders orders = new Orders();
        BeanUtils.copyProperties(ordersSubmitDTO, orders);
        orders.setOrderTime(LocalDateTime.now());
        orders.setPayStatus(Orders.UN_PAID);
        orders.setStatus(Orders.PENDING_PAYMENT);
        orders.setNumber(String.valueOf(System.currentTimeMillis()));
        orders.setAddress(address.detail());
        orders.setPhone(address.phone());
        orders.setConsignee(address.consignee());
        orders.setUserId(userId);
        orderMapper.insert(orders);

        List<OrderDetail> orderDetailList = new ArrayList<>();
        for (ShoppingCartItemDTO cartItem : shoppingCartList) {
            OrderDetail orderDetail = new OrderDetail();
            orderDetail.setOrderId(orders.getId());
            orderDetail.setName(cartItem.name());
            orderDetail.setImage(cartItem.image());
            orderDetail.setDishId(cartItem.dishId());
            orderDetail.setSetmealId(cartItem.setmealId());
            orderDetail.setDishFlavor(cartItem.dishFlavor());
            orderDetail.setNumber(cartItem.number());
            orderDetail.setAmount(cartItem.amount());
            orderDetailList.add(orderDetail);
        }
        orderDetailMapper.insertBatch(orderDetailList);

        requireSuccess(userInnerFeignClient.cleanShoppingCart(), "清空购物车失败");

        return OrderSubmitVO.builder()
                .id(orders.getId())
                .orderTime(orders.getOrderTime())
                .orderNumber(orders.getNumber())
                .orderAmount(orders.getAmount())
                .build();
    }

    /**
     * 订单支付。
     *
     * @param ordersPaymentDTO 支付参数
     * @return 支付结果
     */
    @Override
    public OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code", "ORDERPAID");
        OrderPaymentVO vo = jsonObject.toJavaObject(OrderPaymentVO.class);
        vo.setPackageStr(jsonObject.getString("package"));

        Integer orderPaidStatus = Orders.PAID;
        Integer orderStatus = Orders.TO_BE_CONFIRMED;
        LocalDateTime checkOutTime = LocalDateTime.now();
        String orderNumber = ordersPaymentDTO.getOrderNumber();

        orderMapper.updateStatus(orderStatus, orderPaidStatus, checkOutTime, orderNumber);
        paySuccess(orderNumber);

        Orders paidOrder = orderMapper.getByNumber(orderNumber);
        if (paidOrder == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        WebSocketPushDTO pushDTO = new WebSocketPushDTO();
        pushDTO.setType(1);
        pushDTO.setOrderId(paidOrder.getId());
        pushDTO.setContent("订单号:" + ordersPaymentDTO.getOrderNumber());
        requireSuccess(skyServerNotifyFeignClient.pushWebSocket(pushDTO), "来单消息推送失败");
        return vo;
    }

    /**
     * 支付成功后修改订单状态。
     *
     * @param outTradeNo 商户订单号
     */
    @Override
    public void paySuccess(String outTradeNo) {
        Orders ordersDB = orderMapper.getByNumber(outTradeNo);
        if (ordersDB == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        Orders orders = Orders.builder()
                .id(ordersDB.getId())
                .status(Orders.TO_BE_CONFIRMED)
                .payStatus(Orders.PAID)
                .checkoutTime(LocalDateTime.now())
                .build();
        orderMapper.update(orders);
    }

    /**
     * 历史订单查询。
     *
     * @param ordersPageQueryDTO 分页参数
     * @return 分页结果
     */
    @Override
    public PageResult pageQueryHistoryOrders(OrdersPageQueryDTO ordersPageQueryDTO) {
        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());
        ordersPageQueryDTO.setUserId(BaseContext.getCurrentId());
        Page<Orders> page = orderMapper.pageQuery(ordersPageQueryDTO);

        long total = page.getTotal();
        List<OrderVO> list = new ArrayList<>();
        for (Orders orders : page) {
            Long orderId = orders.getId();
            List<OrderDetail> orderDetailList = orderDetailMapper.listByOrderId(orderId);
            OrderVO orderVO = new OrderVO();
            BeanUtils.copyProperties(orders, orderVO);
            orderVO.setOrderDetailList(orderDetailList);
            list.add(orderVO);
        }
        return new PageResult(total, list);
    }

    /**
     * 订单详情。
     *
     * @param id 订单 ID
     * @return 订单详情
     */
    @Override
    public OrderVO details(Long id) {
        Orders orders = orderMapper.getById(id);
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        List<OrderDetail> orderDetailList = orderDetailMapper.listByOrderId(id);
        OrderVO orderVO = new OrderVO();
        BeanUtils.copyProperties(orders, orderVO);
        orderVO.setOrderDetailList(orderDetailList);
        return orderVO;
    }

    /**
     * 用户取消订单。
     *
     * @param id 订单 ID
     */
    @Override
    public void userCancelById(Long id) {
        Orders ordersDB = orderMapper.getById(id);
        if (ordersDB == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        if (ordersDB.getStatus() > 2) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        Orders orders = new Orders();
        orders.setId(ordersDB.getId());
        if (ordersDB.getStatus().equals(Orders.TO_BE_CONFIRMED)) {
            orders.setPayStatus(Orders.REFUND);
        }

        orders.setStatus(Orders.CANCELLED);
        orders.setCancelReason("用户取消");
        orders.setCancelTime(LocalDateTime.now());
        orderMapper.update(orders);
    }

    /**
     * 再来一单。
     *
     * @param id 订单 ID
     */
    @Override
    public void repetition(Long id) {
        List<OrderDetail> orderDetailList = orderDetailMapper.listByOrderId(id);
        List<ShoppingCartItemDTO> items = new ArrayList<>();
        for (OrderDetail detail : orderDetailList) {
            items.add(new ShoppingCartItemDTO(
                    detail.getDishId(),
                    detail.getSetmealId(),
                    detail.getDishFlavor(),
                    detail.getNumber(),
                    detail.getAmount(),
                    detail.getName(),
                    detail.getImage()
            ));
        }
        requireSuccess(userInnerFeignClient.repetition(items), "再来一单写入购物车失败");
    }

    /**
     * 客户催单。
     *
     * @param id 订单 ID
     */
    @Override
    public void reminder(Long id) {
        Orders ordersDB = orderMapper.getById(id);
        if (ordersDB == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        if (!Orders.TO_BE_CONFIRMED.equals(ordersDB.getStatus())) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        String reminderKey = REMINDER_KEY_PREFIX + id;
        Boolean canReminder = stringRedisTemplate.opsForValue()
                .setIfAbsent(reminderKey, "1", REMINDER_COOLDOWN_MINUTES, TimeUnit.MINUTES);
        if (!Boolean.TRUE.equals(canReminder)) {
            throw new OrderBusinessException(MessageConstant.ORDER_REMINDER_TOO_FREQUENT);
        }

        WebSocketPushDTO pushDTO = new WebSocketPushDTO();
        pushDTO.setType(2);
        pushDTO.setOrderId(id);
        pushDTO.setContent("订单号：" + ordersDB.getNumber());
        try {
            requireSuccess(skyServerNotifyFeignClient.pushWebSocket(pushDTO), "催单消息推送失败");
        } catch (RuntimeException ex) {
            stringRedisTemplate.delete(reminderKey);
            throw ex;
        }
    }

    /**
     * 校验远程返回结果是否成功。
     *
     * @param result 远程返回结果
     * @param defaultMessage 默认异常信息
     */
    private void requireSuccess(Result<?> result, String defaultMessage) {
        if (result == null || result.getCode() == null || result.getCode() != 1) {
            throw new OrderBusinessException(defaultMessage);
        }
    }

    /**
     * 提交订单前校验购物车中商品是否仍可售。
     *
     * <p>若存在下架商品，将自动从购物车移除并中断下单，提示用户返回购物车确认。</p>
     *
     * @param shoppingCartList 购物车条目列表
     */
    private void validateShoppingCartAvailability(List<ShoppingCartItemDTO> shoppingCartList) {
        List<ShoppingCartItemDTO> invalidItems = new ArrayList<>();
        for (ShoppingCartItemDTO cartItem : shoppingCartList) {
            if (!isCartItemAvailable(cartItem)) {
                invalidItems.add(cartItem);
            }
        }

        if (!invalidItems.isEmpty()) {
            requireSuccess(userInnerFeignClient.removeInvalidItems(invalidItems), "删除下架商品失败");
            throw new ShoppingCartBusinessException(MessageConstant.SHOPPING_CART_CONTAINS_UNAVAILABLE_ITEMS);
        }
    }

    /**
     * 校验单个购物车条目是否仍可售。
     *
     * @param cartItem 购物车条目
     * @return true 表示可售
     */
    private boolean isCartItemAvailable(ShoppingCartItemDTO cartItem) {
        if (cartItem == null) {
            return false;
        }

        if (cartItem.dishId() != null) {
            Result<ProductDetailDTO> result = productFeignClient.getDishById(cartItem.dishId());
            return result != null && Integer.valueOf(1).equals(result.getCode()) && result.getData() != null;
        }

        if (cartItem.setmealId() != null) {
            Result<ProductDetailDTO> result = productFeignClient.getSetmealById(cartItem.setmealId());
            return result != null && Integer.valueOf(1).equals(result.getCode()) && result.getData() != null;
        }

        return false;
    }

    /**
     * 检查客户收货地址是否超出配送范围。
     *
     * @param address 收货地址
     */
    private void checkOutOfRange(String address) {
        Map<String, String> map = new HashMap<>();
        map.put("address", shopAddress);
        map.put("output", "json");
        map.put("ak", ak);

        String shopCoordinate = HttpClientUtil.doGet("https://api.map.baidu.com/geocoding/v3", map);
        JSONObject jsonObject = JSON.parseObject(shopCoordinate);
        if (!"0".equals(jsonObject.getString("status"))) {
            throw new OrderBusinessException("店铺地址解析失败");
        }

        JSONObject location = jsonObject.getJSONObject("result").getJSONObject("location");
        String lat = location.getString("lat");
        String lng = location.getString("lng");
        String shopLngLat = lat + "," + lng;

        map.put("address", address);
        String userCoordinate = HttpClientUtil.doGet("https://api.map.baidu.com/geocoding/v3", map);
        jsonObject = JSON.parseObject(userCoordinate);
        if (!"0".equals(jsonObject.getString("status"))) {
            throw new OrderBusinessException("收货地址解析失败");
        }

        location = jsonObject.getJSONObject("result").getJSONObject("location");
        lat = location.getString("lat");
        lng = location.getString("lng");
        String userLngLat = lat + "," + lng;

        map.put("origin", shopLngLat);
        map.put("destination", userLngLat);
        map.put("steps_info", "0");
        String json = HttpClientUtil.doGet("https://api.map.baidu.com/directionlite/v1/driving", map);

        jsonObject = JSON.parseObject(json);
        if (!"0".equals(jsonObject.getString("status"))) {
            throw new OrderBusinessException("配送路线规划失败");
        }

        JSONObject result = jsonObject.getJSONObject("result");
        JSONArray jsonArray = (JSONArray) result.get("routes");
        Integer distance = (Integer) ((JSONObject) jsonArray.get(0)).get("distance");
        if (distance > 5000) {
            throw new OrderBusinessException("超出配送范围");
        }
    }
}
