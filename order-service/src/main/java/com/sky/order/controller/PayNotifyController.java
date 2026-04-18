package com.sky.order.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sky.order.service.OrderManagementService;
import com.sky.properties.WeChatProperties;
import com.wechat.pay.contrib.apache.httpclient.util.AesUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.entity.ContentType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 微信支付回调控制器。
 *
 * <p>支付回调处理逻辑已迁移至 order-service，网关负责将 /notify/** 转发到本服务。</p>
 */
@RestController
@RequestMapping("/notify")
@Slf4j
public class PayNotifyController {

    private final OrderManagementService orderManagementService;
    private final WeChatProperties weChatProperties;

    /**
     * 构造器注入。
     *
     * @param orderManagementService 订单管理服务
     * @param weChatProperties 微信配置
     */
    public PayNotifyController(OrderManagementService orderManagementService,
                               WeChatProperties weChatProperties) {
        this.orderManagementService = orderManagementService;
        this.weChatProperties = weChatProperties;
    }

    /**
     * 支付成功回调。
     *
     * @param request 回调请求
     * @param response 回调响应
     * @throws Exception 处理异常
     */
    @RequestMapping("/paySuccess")
    public void paySuccessNotify(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String body = readData(request);
        log.info("支付成功回调: {}", body);

        String plainText = decryptData(body);
        log.info("支付回调解密后文本: {}", plainText);

        JSONObject jsonObject = JSON.parseObject(plainText);
        String outTradeNo = jsonObject.getString("out_trade_no");
        String transactionId = jsonObject.getString("transaction_id");

        log.info("商户订单号: {}", outTradeNo);
        log.info("微信支付交易号: {}", transactionId);

        orderManagementService.paySuccess(outTradeNo);

        responseToWeixin(response);
    }

    /**
     * 读取回调报文。
     *
     * @param request HTTP 请求
     * @return 请求体字符串
     * @throws Exception 读取异常
     */
    private String readData(HttpServletRequest request) throws Exception {
        BufferedReader reader = request.getReader();
        StringBuilder result = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            if (result.length() > 0) {
                result.append("\n");
            }
            result.append(line);
        }
        return result.toString();
    }

    /**
     * 解密微信回调报文。
     *
     * @param body 回调报文
     * @return 解密后文本
     * @throws Exception 解密异常
     */
    private String decryptData(String body) throws Exception {
        JSONObject resultObject = JSON.parseObject(body);
        JSONObject resource = resultObject.getJSONObject("resource");
        String ciphertext = resource.getString("ciphertext");
        String nonce = resource.getString("nonce");
        String associatedData = resource.getString("associated_data");

        AesUtil aesUtil = new AesUtil(weChatProperties.getApiV3Key().getBytes(StandardCharsets.UTF_8));
        return aesUtil.decryptToString(
                associatedData.getBytes(StandardCharsets.UTF_8),
                nonce.getBytes(StandardCharsets.UTF_8),
                ciphertext
        );
    }

    /**
     * 响应微信服务器。
     *
     * @param response HTTP 响应
     * @throws Exception 写出异常
     */
    private void responseToWeixin(HttpServletResponse response) throws Exception {
        response.setStatus(200);
        Map<String, Object> map = new HashMap<>();
        map.put("code", "SUCCESS");
        map.put("message", "SUCCESS");
        response.setHeader("Content-type", ContentType.APPLICATION_JSON.toString());
        response.getOutputStream().write(JSON.toJSONString(map).getBytes(StandardCharsets.UTF_8));
        response.flushBuffer();
    }
}
