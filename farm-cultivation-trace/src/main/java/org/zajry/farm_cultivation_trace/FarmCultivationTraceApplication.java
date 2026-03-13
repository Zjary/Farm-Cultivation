package org.zajry.farm_cultivation_trace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 溯源分析服务
 */
@EnableDiscoveryClient
@SpringBootApplication
public class FarmCultivationTraceApplication {
    public static void main(String[] args) {
        SpringApplication.run(FarmCultivationTraceApplication.class, args);
    }
}
