package org.zajry.farm_cultivation_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class FarmCultivationGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(FarmCultivationGatewayApplication.class, args);
    }
}
