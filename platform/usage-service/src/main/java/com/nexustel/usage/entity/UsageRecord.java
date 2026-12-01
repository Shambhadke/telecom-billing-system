package com.nexustel.usage.entity;

import com.nexustel.common.BaseDocument;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Table(name = "usage_records")
public class UsageRecord extends BaseDocument {
    @Column(name = "customer_id", nullable = false, length = 24)
    private String customerId;
    @Column(nullable = false, length = 20)
    private String type;
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(nullable = false, columnDefinition = "numeric(14,4)")
    private double quantity;
    @Column(nullable = false, length = 10)
    private String unit;
    @Column(name = "usage_date", nullable = false)
    private Instant usageDate;
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(nullable = false, columnDefinition = "numeric(14,2)")
    private double charge;
    @Column(name = "billing_period", nullable = false, length = 10)
    private String billingPeriod;
    @Column(name = "is_billed", nullable = false)
    private boolean billed;

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public Instant getUsageDate() { return usageDate; }
    public void setUsageDate(Instant usageDate) { this.usageDate = usageDate; }
    public double getCharge() { return charge; }
    public void setCharge(double charge) { this.charge = charge; }
    public String getBillingPeriod() { return billingPeriod; }
    public void setBillingPeriod(String billingPeriod) { this.billingPeriod = billingPeriod; }
    public boolean isBilled() { return billed; }
    public void setBilled(boolean billed) { this.billed = billed; }
}
