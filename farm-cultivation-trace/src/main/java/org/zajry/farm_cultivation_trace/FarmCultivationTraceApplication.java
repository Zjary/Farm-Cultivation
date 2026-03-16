package org.zajry.farm_cultivation_trace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * 溯源分析服务
 */
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "org.zajry.example.client")
@SpringBootApplication
@ComponentScan("org.zajry")
public class FarmCultivationTraceApplication {
    public static void main(String[] args) {
        SpringApplication.run(FarmCultivationTraceApplication.class, args);
    }
}
