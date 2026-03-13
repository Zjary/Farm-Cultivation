package org.zajry.farm_cultivation_base;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

// 基础数据服务
@EnableDiscoveryClient
@SpringBootApplication
public class FarmCultivationBaseApplication {
    public static void main(String[] args) {
        SpringApplication.run(FarmCultivationBaseApplication.class, args);
    }
}
