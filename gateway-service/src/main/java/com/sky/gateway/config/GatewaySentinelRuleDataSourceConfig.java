package com.sky.gateway.config;

import com.alibaba.csp.sentinel.adapter.gateway.common.api.ApiDefinition;
import com.alibaba.csp.sentinel.adapter.gateway.common.api.GatewayApiDefinitionManager;
import com.alibaba.csp.sentinel.adapter.gateway.common.rule.GatewayFlowRule;
import com.alibaba.csp.sentinel.adapter.gateway.common.rule.GatewayRuleManager;
import com.alibaba.fastjson.JSON;
import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.config.listener.Listener;
import jakarta.annotation.PostConstruct;
import java.util.Collections;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.Executor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Configuration
public class GatewaySentinelRuleDataSourceConfig {

    private static final Logger log = LoggerFactory.getLogger(GatewaySentinelRuleDataSourceConfig.class);

    private static final long CONFIG_TIMEOUT_MS = 5000L;

    @Value("${spring.cloud.sentinel.datasource.gateway-flow-rules.nacos.server-addr:${spring.cloud.nacos.server-addr:127.0.0.1:8848}}")
    private String flowRuleServerAddr;

    @Value("${spring.cloud.sentinel.datasource.gateway-flow-rules.nacos.username:${spring.cloud.nacos.username:nacos}}")
    private String flowRuleUsername;

    @Value("${spring.cloud.sentinel.datasource.gateway-flow-rules.nacos.password:${spring.cloud.nacos.password:nacos}}")
    private String flowRulePassword;

    @Value("${spring.cloud.sentinel.datasource.gateway-flow-rules.nacos.namespace:}")
    private String flowRuleNamespace;

    @Value("${spring.cloud.sentinel.datasource.gateway-flow-rules.nacos.group-id:${spring.cloud.sentinel.datasource.gateway-flow-rules.nacos.groupId:SKY_GROUP}}")
    private String flowRuleGroupId;

    @Value("${spring.cloud.sentinel.datasource.gateway-flow-rules.nacos.data-id:${spring.cloud.sentinel.datasource.gateway-flow-rules.nacos.dataId:gateway-service-gateway-flow-rules}}")
    private String flowRuleDataId;

    @Value("${spring.cloud.sentinel.datasource.gateway-api-group-rules.nacos.server-addr:${spring.cloud.nacos.server-addr:127.0.0.1:8848}}")
    private String apiGroupServerAddr;

    @Value("${spring.cloud.sentinel.datasource.gateway-api-group-rules.nacos.username:${spring.cloud.nacos.username:nacos}}")
    private String apiGroupUsername;

    @Value("${spring.cloud.sentinel.datasource.gateway-api-group-rules.nacos.password:${spring.cloud.nacos.password:nacos}}")
    private String apiGroupPassword;

    @Value("${spring.cloud.sentinel.datasource.gateway-api-group-rules.nacos.namespace:}")
    private String apiGroupNamespace;

    @Value("${spring.cloud.sentinel.datasource.gateway-api-group-rules.nacos.group-id:${spring.cloud.sentinel.datasource.gateway-api-group-rules.nacos.groupId:SKY_GROUP}}")
    private String apiGroupGroupId;

    @Value("${spring.cloud.sentinel.datasource.gateway-api-group-rules.nacos.data-id:${spring.cloud.sentinel.datasource.gateway-api-group-rules.nacos.dataId:gateway-service-gateway-api-group-rules}}")
    private String apiGroupDataId;

    private ConfigService flowRuleConfigService;

    private ConfigService apiDefinitionConfigService;

    @PostConstruct
    public void registerGatewayRuleDataSources() {
        registerGatewayFlowRules();
        registerGatewayApiDefinitions();
    }

    private void registerGatewayFlowRules() {
        try {
            flowRuleConfigService = NacosFactory.createConfigService(
                    nacosProperties(flowRuleServerAddr, flowRuleUsername, flowRulePassword, flowRuleNamespace));
            String source = flowRuleConfigService.getConfig(flowRuleDataId, flowRuleGroupId, CONFIG_TIMEOUT_MS);
            loadGatewayFlowRules(source);
            flowRuleConfigService.addListener(flowRuleDataId, flowRuleGroupId, new Listener() {
                @Override
                public Executor getExecutor() {
                    return null;
                }

                @Override
                public void receiveConfigInfo(String configInfo) {
                    loadGatewayFlowRules(configInfo);
                }
            });
        } catch (Exception ex) {
            log.warn("Failed to register gateway flow rules from Nacos, dataId={}, group={}",
                    flowRuleDataId, flowRuleGroupId, ex);
        }
    }

    private void registerGatewayApiDefinitions() {
        try {
            apiDefinitionConfigService = NacosFactory.createConfigService(
                    nacosProperties(apiGroupServerAddr, apiGroupUsername, apiGroupPassword, apiGroupNamespace));
            String source = apiDefinitionConfigService.getConfig(apiGroupDataId, apiGroupGroupId, CONFIG_TIMEOUT_MS);
            loadGatewayApiDefinitions(source);
            apiDefinitionConfigService.addListener(apiGroupDataId, apiGroupGroupId, new Listener() {
                @Override
                public Executor getExecutor() {
                    return null;
                }

                @Override
                public void receiveConfigInfo(String configInfo) {
                    loadGatewayApiDefinitions(configInfo);
                }
            });
        } catch (Exception ex) {
            log.warn("Failed to register gateway API definitions from Nacos, dataId={}, group={}",
                    apiGroupDataId, apiGroupGroupId, ex);
        }
    }

    private void loadGatewayFlowRules(String source) {
        Set<GatewayFlowRule> rules = parseSet(source, GatewayFlowRule.class);
        GatewayRuleManager.loadRules(rules);
        log.info("Gateway flow rules loaded from Nacos: dataId={}, group={}, size={}",
                flowRuleDataId, flowRuleGroupId, rules.size());
    }

    private void loadGatewayApiDefinitions(String source) {
        Set<ApiDefinition> definitions = parseSet(source, ApiDefinition.class);
        GatewayApiDefinitionManager.loadApiDefinitions(definitions);
        log.info("Gateway API definitions loaded from Nacos: dataId={}, group={}, size={}",
                apiGroupDataId, apiGroupGroupId, definitions.size());
    }

    private <T> Set<T> parseSet(String source, Class<T> ruleClass) {
        if (!StringUtils.hasText(source)) {
            return Collections.emptySet();
        }
        return new HashSet<>(JSON.parseArray(source, ruleClass));
    }

    private Properties nacosProperties(String serverAddr, String username, String password, String namespace) {
        Properties properties = new Properties();
        properties.setProperty("serverAddr", serverAddr);
        properties.setProperty("username", username);
        properties.setProperty("password", password);
        if (StringUtils.hasText(namespace)) {
            properties.setProperty("namespace", namespace);
        }
        return properties;
    }
}
