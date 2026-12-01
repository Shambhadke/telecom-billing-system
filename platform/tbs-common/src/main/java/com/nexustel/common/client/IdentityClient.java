package com.nexustel.common.client;

import com.nexustel.common.dto.UserSummary;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "identity-service")
public interface IdentityClient {
    @GetMapping("/internal/users/{id}")
    UserSummary byId(@PathVariable("id") String id);

    @GetMapping("/internal/users/search")
    List<UserSummary> search(@RequestParam("q") String q);

    @PostMapping("/internal/users/batch")
    List<UserSummary> batch(@RequestBody List<String> ids);
}
