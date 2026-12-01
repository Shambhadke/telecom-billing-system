package com.nexustel.customer.service;

import com.nexustel.common.ApiException;
import com.nexustel.common.HexIds;
import com.nexustel.common.client.BillingClient;
import com.nexustel.common.client.CatalogClient;
import com.nexustel.common.client.IdentityClient;
import com.nexustel.common.client.UsageClient;
import com.nexustel.common.dto.Address;
import com.nexustel.common.dto.CustomerView;
import com.nexustel.common.dto.InvoiceView;
import com.nexustel.common.dto.PageMeta;
import com.nexustel.common.dto.ProvisionRequest;
import com.nexustel.common.dto.SubscriptionView;
import com.nexustel.common.dto.UsageView;
import com.nexustel.common.dto.UserSummary;
import com.nexustel.customer.entity.Customer;
import com.nexustel.customer.repo.CustomerRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class CustomerService {
    private final CustomerRepository customers;
    private final IdentityClient identityClient;
    private final CatalogClient catalogClient;
    private final BillingClient billingClient;
    private final UsageClient usageClient;

    public CustomerService(CustomerRepository customers, IdentityClient identityClient, CatalogClient catalogClient,
                           BillingClient billingClient, UsageClient usageClient) {
        this.customers = customers;
        this.identityClient = identityClient;
        this.catalogClient = catalogClient;
        this.billingClient = billingClient;
        this.usageClient = usageClient;
    }

    public Map<String, Object> list(String search, String status, int page, int limit) {
        List<String> userIds = List.of();
        if (search != null && !search.isBlank()) {
            userIds = identityClient.search(search).stream().map(UserSummary::getId).toList();
        }
        List<String> ids = userIds;
        Page<Customer> result = customers.findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(root.get("accountStatus"), status));
            }
            if (search != null && !search.isBlank()) {
                String like = "%" + search.toLowerCase(Locale.ROOT) + "%";
                List<Predicate> ors = new ArrayList<>();
                ors.add(cb.like(cb.lower(root.get("customerCode")), like));
                ors.add(cb.like(cb.lower(root.get("phone")), like));
                if (!ids.isEmpty()) {
                    ors.add(root.get("userId").in(ids));
                }
                predicates.add(cb.or(ors.toArray(Predicate[]::new)));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        }, PageRequest.of(Math.max(page - 1, 0), limit, Sort.by(Sort.Direction.DESC, "createdAt")));

        List<CustomerView> rows = result.getContent().stream().map(customer -> {
            CustomerView view = toView(customer, true);
            view.setActiveSubscription(activeOrNull(customer.getId()));
            return view;
        }).toList();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("data", rows);
        body.put("pagination", PageMeta.of(result.getTotalElements(), page, limit));
        return body;
    }

    public Map<String, Object> getOne(String idOrCode, String role, String userId) {
        Customer customer = resolve(idOrCode);
        if ("CUSTOMER".equals(role)) {
            Customer own = customers.findByUserId(userId)
                    .orElseThrow(() -> new ApiException(403, "You are not authorized to view other customer records."));
            if (!own.getId().equals(customer.getId())) {
                throw new ApiException(403, "You are not authorized to view other customer records.");
            }
        }
        CustomerView view = toView(customer, true);
        SubscriptionView subscription = activeOrNull(customer.getId());
        List<InvoiceView> invoices = billingClient.forCustomer(customer.getId(), 5);
        List<UsageView> usage = usageClient.recent(customer.getId(), 10);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("customer", view);
        data.put("subscription", subscription);
        data.put("invoices", invoices);
        data.put("recentUsage", usage);
        return Map.of("success", true, "data", data);
    }

    @Transactional
    public Map<String, Object> update(String id, Map<String, Object> body) {
        Customer customer = customers.findById(id).orElseThrow(() -> new ApiException(404, "Customer not found."));
        if (body.get("accountStatus") != null) {
            customer.setAccountStatus(String.valueOf(body.get("accountStatus")));
        }
        if (body.get("phone") != null) {
            customer.setPhone(String.valueOf(body.get("phone")));
        }
        if (body.get("address") instanceof Map<?, ?> map) {
            Address address = customer.getAddress() == null ? new Address() : customer.getAddress();
            if (map.get("street") != null) address.setStreet(String.valueOf(map.get("street")));
            if (map.get("city") != null) address.setCity(String.valueOf(map.get("city")));
            if (map.get("state") != null) address.setState(String.valueOf(map.get("state")));
            if (map.get("pincode") != null) address.setPincode(String.valueOf(map.get("pincode")));
            customer.setAddress(address);
        }
        customers.save(customer);
        Map<String, Object> bodyOut = new LinkedHashMap<>();
        bodyOut.put("success", true);
        bodyOut.put("message", "Customer details updated successfully");
        bodyOut.put("data", toView(customer, false));
        return bodyOut;
    }

    @Transactional
    public CustomerView provision(ProvisionRequest request) {
        return customers.findByUserId(request.userId()).map(existing -> toView(existing, false)).orElseGet(() -> {
            Customer customer = new Customer();
            customer.setUserId(request.userId());
            customer.setCustomerCode("CUST" + (1001 + customers.count()));
            customer.setPhone(request.phone() == null || request.phone().isBlank() ? "+1 (555) 019-2834" : request.phone());
            Address address = request.address();
            if (address == null || address.getStreet() == null) {
                address = Address.defaultAddress();
            }
            customer.setAddress(address);
            customer.setAccountStatus("ACTIVE");
            customers.save(customer);
            return toView(customer, false);
        });
    }

    public CustomerView byUser(String userId) {
        return customers.findByUserId(userId).map(c -> toView(c, false))
                .orElseThrow(() -> new ApiException(404, "Customer record not found."));
    }

    public CustomerView byId(String id) {
        return toView(customers.findById(id).orElseThrow(() -> new ApiException(404, "Customer record not found.")), true);
    }

    public CustomerView byCode(String code) {
        return toView(customers.findByCustomerCodeIgnoreCase(code)
                .orElseThrow(() -> new ApiException(404, "Customer record not found.")), false);
    }

    public List<CustomerView> batch(List<String> ids) {
        return customers.findByIdIn(ids).stream().map(c -> toView(c, true)).toList();
    }

    public Map<String, Long> counts() {
        return Map.of(
                "totalCustomers", customers.count(),
                "suspendedCustomersCount", customers.countByAccountStatus("SUSPENDED"));
    }

    private SubscriptionView activeOrNull(String customerId) {
        try {
            return catalogClient.active(customerId);
        } catch (ApiException ex) {
            if (ex.getStatus() == 404) {
                return null;
            }
            throw ex;
        }
    }

    private Customer resolve(String idOrCode) {
        if (HexIds.isObjectId(idOrCode)) {
            return customers.findById(idOrCode)
                    .orElseThrow(() -> new ApiException(404, "Customer record not found."));
        }
        return customers.findByCustomerCodeIgnoreCase(idOrCode)
                .orElseThrow(() -> new ApiException(404, "Customer record not found."));
    }

    private CustomerView toView(Customer customer, boolean populateUser) {
        CustomerView view = new CustomerView();
        view.setId(customer.getId());
        if (populateUser) {
            try {
                view.setUserId(identityClient.byId(customer.getUserId()));
            } catch (ApiException ex) {
                view.setUserId(customer.getUserId());
            }
        } else {
            view.setUserId(customer.getUserId());
        }
        view.setCustomerCode(customer.getCustomerCode());
        view.setPhone(customer.getPhone());
        view.setAddress(customer.getAddress());
        view.setAccountStatus(customer.getAccountStatus());
        view.setCreatedAt(customer.getCreatedAt());
        view.setUpdatedAt(customer.getUpdatedAt());
        return view;
    }
}
