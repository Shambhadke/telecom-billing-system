package com.nexustel.customer.web;

import com.nexustel.common.RequestAuth;
import com.nexustel.common.dto.CustomerView;
import com.nexustel.common.dto.ProvisionRequest;
import com.nexustel.customer.service.CustomerService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/api/customers")
    public Map<String, Object> list(HttpServletRequest request,
                                    @RequestParam(required = false) String search,
                                    @RequestParam(required = false) String status,
                                    @RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "10") int limit) {
        RequestAuth.requireRole(request, "ADMIN", "SUPPORT");
        return customerService.list(search, status, page, limit);
    }

    @GetMapping("/api/customers/{id}")
    public Map<String, Object> one(HttpServletRequest request, @PathVariable String id) {
        return customerService.getOne(id, RequestAuth.role(request), RequestAuth.userId(request));
    }

    @PutMapping("/api/customers/{id}")
    public Map<String, Object> update(HttpServletRequest request, @PathVariable String id, @RequestBody Map<String, Object> body) {
        RequestAuth.requireRole(request, "ADMIN", "SUPPORT");
        return customerService.update(id, body);
    }

    @PostMapping("/internal/customers/provision")
    public CustomerView provision(@RequestBody ProvisionRequest request) {
        return customerService.provision(request);
    }

    @GetMapping("/internal/customers/by-user/{userId}")
    public CustomerView byUser(@PathVariable String userId) {
        return customerService.byUser(userId);
    }

    @GetMapping("/internal/customers/by-code/{code}")
    public CustomerView byCode(@PathVariable String code) {
        return customerService.byCode(code);
    }

    @GetMapping("/internal/customers/counts")
    public Map<String, Long> counts() {
        return customerService.counts();
    }

    @GetMapping("/internal/customers/{id}")
    public CustomerView byId(@PathVariable String id) {
        return customerService.byId(id);
    }

    @PostMapping("/internal/customers/batch")
    public List<CustomerView> batch(@RequestBody List<String> ids) {
        return customerService.batch(ids);
    }
}
