package org.zajry.farm_cultivation_base;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

// 基础数据服务
@EnableDiscoveryClient
@SpringBootApplication
@EnableCaching
@ComponentScan("org.zajry")
@MapperScan(basePackages = "org.zajry.farm_cultivation_base.mapper")//扫描Mapper接口
public class FarmCultivationBaseApplication {
    public static void main(String[] args) {
        SpringApplication.run(FarmCultivationBaseApplication.class, args);
    }
}
