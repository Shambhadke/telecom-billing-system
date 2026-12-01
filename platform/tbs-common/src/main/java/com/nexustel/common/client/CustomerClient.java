package com.nexustel.common.client;

import com.nexustel.common.dto.CustomerView;
import com.nexustel.common.dto.ProvisionRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

@FeignClient(name = "customer-service")
public interface CustomerClient {
    @PostMapping("/internal/customers/provision")
    CustomerView provision(@RequestBody ProvisionRequest request);

    @GetMapping("/internal/customers/by-user/{userId}")
    CustomerView byUser(@PathVariable("userId") String userId);

    @GetMapping("/internal/customers/{id}")
    CustomerView byId(@PathVariable("id") String id);

    @GetMapping("/internal/customers/by-code/{code}")
    CustomerView byCode(@PathVariable("code") String code);

    @PostMapping("/internal/customers/batch")
    List<CustomerView> batch(@RequestBody List<String> ids);

    @GetMapping("/internal/customers/counts")
    Map<String, Long> counts();
}
