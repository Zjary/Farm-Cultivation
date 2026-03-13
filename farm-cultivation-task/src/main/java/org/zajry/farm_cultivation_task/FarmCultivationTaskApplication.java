package org.zajry.farm_cultivation_task;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 任务协作服务
 */
@EnableDiscoveryClient
@SpringBootApplication
public class FarmCultivationTaskApplication {
    public static void main(String[] args) {
        SpringApplication.run(FarmCultivationTaskApplication.class, args);
    }
}
