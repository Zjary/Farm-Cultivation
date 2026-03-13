package org.zajry.example.client.orderClient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@FeignClient("farm-cultivationOrder")
//@RequestMapping("")
public interface TestOrderClient {
   @PostMapping("/v1/get")
   public String get();
}
