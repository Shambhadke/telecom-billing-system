package com.nexustel.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomerView {
    @JsonProperty("_id")
    private String id;
    private Object userId;
    private String customerCode;
    private String phone;
    private Address address;
    private String accountStatus;
    private Instant createdAt;
    private Instant updatedAt;
    private SubscriptionView activeSubscription;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Object getUserId() { return userId; }
    public void setUserId(Object userId) { this.userId = userId; }
    public String getCustomerCode() { return customerCode; }
    public void setCustomerCode(String customerCode) { this.customerCode = customerCode; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }
    public String getAccountStatus() { return accountStatus; }
    public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public SubscriptionView getActiveSubscription() { return activeSubscription; }
    public void setActiveSubscription(SubscriptionView activeSubscription) { this.activeSubscription = activeSubscription; }
}
