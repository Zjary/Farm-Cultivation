package org.zajry.farm_cultivation_agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "org.zajry.example.client")
@ComponentScan(basePackages = {"org.zajry.farm_cultivation_agent", "org.zajry.farm_cultivation_common"})
public class FarmCultivationAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(FarmCultivationAgentApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  Farm Cultivation Agent 启动成功   \n" +
                "   AI Agent 服务已就绪，等待对话...");
    }

}
