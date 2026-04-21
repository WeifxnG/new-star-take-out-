package com.sky.order.config;

import com.github.pagehelper.PageInterceptor;
import java.util.Properties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis 分页插件配置。
 *
 * <p>显式注册 PageInterceptor，保证订单分页查询的 limit 与 total 正确返回。</p>
 */
@Configuration
public class MybatisPageHelperConfiguration {

    /**
     * 注册 PageHelper 拦截器。
     *
     * @return 分页拦截器
     */
    @Bean
    @ConditionalOnMissingBean(PageInterceptor.class)
    public PageInterceptor pageInterceptor() {
        PageInterceptor interceptor = new PageInterceptor();
        Properties properties = new Properties();
        properties.setProperty("helperDialect", "mysql");
        properties.setProperty("reasonable", "true");
        properties.setProperty("supportMethodsArguments", "true");
        properties.setProperty("params", "count=countSql");
        interceptor.setProperties(properties);
        return interceptor;
    }
}
