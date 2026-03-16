package org.zajry.farm_cultivation_plant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.transaction.annotation.EnableTransactionManagement;

//种植计划
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "org.zajry.example.client")
@SpringBootApplication
@EnableTransactionManagement
@ComponentScan("org.zajry")
public class FarmCultivationPlantApplication {

    public static void main(String[] args) {
        SpringApplication.run(FarmCultivationPlantApplication.class, args);
    }

}
