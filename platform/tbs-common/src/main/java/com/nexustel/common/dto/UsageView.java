package com.nexustel.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UsageView {
    @JsonProperty("_id")
    private String id;
    private Object customerId;
    private String type;
    private double quantity;
    private String unit;
    private Instant usageDate;
    private double charge;
    private String billingPeriod;
    private boolean isBilled;
    private Instant createdAt;
    private Instant updatedAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Object getCustomerId() { return customerId; }
    public void setCustomerId(Object customerId) { this.customerId = customerId; }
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
    public boolean getIsBilled() { return isBilled; }
    public void setIsBilled(boolean billed) { isBilled = billed; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
