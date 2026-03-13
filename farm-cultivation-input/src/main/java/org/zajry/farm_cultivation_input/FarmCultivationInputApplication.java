package org.zajry.farm_cultivation_input;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

// 投入品管理服务
@EnableDiscoveryClient
@SpringBootApplication
public class FarmCultivationInputApplication {
    public static void main(String[] args) {
        SpringApplication.run(FarmCultivationInputApplication.class, args);
    }
}
