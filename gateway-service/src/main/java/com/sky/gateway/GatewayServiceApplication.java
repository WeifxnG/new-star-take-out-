package com.sky.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.sky")
public class GatewayServiceApplication {

    private static final String DEFAULT_APP_NAME = "gateway-service";
    private static final String DEFAULT_DASHBOARD = "127.0.0.1:8090";
    private static final String DEFAULT_TRANSPORT_PORT = "8719";

    public static void main(String[] args) {
        configureSentinelRuntime();
        SpringApplication.run(GatewayServiceApplication.class, args);
    }

    private static void configureSentinelRuntime() {
        setIfAbsent("project.name", getenvOrDefault("SPRING_APPLICATION_NAME", DEFAULT_APP_NAME));
        setIfAbsent("csp.sentinel.dashboard.server", getenvOrDefault("SENTINEL_DASHBOARD", DEFAULT_DASHBOARD));
        setIfAbsent("csp.sentinel.api.port", getenvOrDefault("SENTINEL_GATEWAY_TRANSPORT_PORT", DEFAULT_TRANSPORT_PORT));
    }

    private static void setIfAbsent(String key, String value) {
        if (System.getProperty(key) == null || System.getProperty(key).isBlank()) {
            System.setProperty(key, value);
        }
    }

    private static String getenvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
