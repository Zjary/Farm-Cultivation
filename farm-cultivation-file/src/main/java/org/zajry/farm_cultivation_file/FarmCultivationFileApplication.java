package org.zajry.farm_cultivation_file;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

// 文件存储服务
@EnableDiscoveryClient
@SpringBootApplication
public class FarmCultivationFileApplication {
    public static void main(String[] args) {
        SpringApplication.run(FarmCultivationFileApplication.class, args);
    }
}
