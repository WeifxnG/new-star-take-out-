package com.sky.order.config;

import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import com.sky.order.constant.SentinelResourceConstants;
import jakarta.annotation.PostConstruct;
import java.util.List;
import org.springframework.context.annotation.Configuration;

/**
 * Sentinel 规则初始化配置。
 *
 * <p>阶段6要求：在 Feign 入口至少配置一条限流/熔断规则。</p>
 */
@Configuration
public class SentinelRuleConfig {

    /**
     * 初始化限流规则。
     */
    @PostConstruct
    public void initRules() {
        FlowRule flowRule = new FlowRule();
        flowRule.setResource(SentinelResourceConstants.FEIGN_PRODUCT_QUERY_RESOURCE);
        flowRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        flowRule.setCount(2D);
        FlowRuleManager.loadRules(List.of(flowRule));
    }
}
