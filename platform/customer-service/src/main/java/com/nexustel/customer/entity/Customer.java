package com.nexustel.customer.entity;

import com.nexustel.common.BaseDocument;
import com.nexustel.common.dto.Address;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "customers")
public class Customer extends BaseDocument {
    @Column(name = "user_id", nullable = false, unique = true, length = 24)
    private String userId;
    @Column(name = "customer_code", nullable = false, unique = true)
    private String customerCode;
    @Column(nullable = false)
    private String phone;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Address address;
    @Column(name = "account_status", nullable = false, length = 20)
    private String accountStatus;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getCustomerCode() { return customerCode; }
    public void setCustomerCode(String customerCode) { this.customerCode = customerCode; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }
    public String getAccountStatus() { return accountStatus; }
    public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }
}
