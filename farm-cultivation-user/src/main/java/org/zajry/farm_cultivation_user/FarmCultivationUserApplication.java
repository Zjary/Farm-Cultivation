package org.zajry.farm_cultivation_user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
//@SpringBootApplication(scanBasePackages = "org.zajry.farm_cultivation_user")
@EnableFeignClients(basePackages = "org.zajry.example.client")//扫描到fegin的路径
public class FarmCultivationUserApplication {
    public static void main(String[] args) {
        SpringApplication.run(FarmCultivationUserApplication.class, args);
    }
}
