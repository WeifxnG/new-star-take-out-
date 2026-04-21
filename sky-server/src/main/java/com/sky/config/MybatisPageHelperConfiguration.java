package com.sky.config;

import com.github.pagehelper.PageInterceptor;
import java.util.Properties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis 分页插件配置。
 *
 * <p>在 Spring Boot 3 + MyBatis 3 场景下显式注册 PageInterceptor，
 * 确保 PageHelper 的分页与总数统计能力生效。</p>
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
