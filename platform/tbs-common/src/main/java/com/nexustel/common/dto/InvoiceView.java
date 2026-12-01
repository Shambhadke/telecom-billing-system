package com.nexustel.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class InvoiceView {
    @JsonProperty("_id")
    private String id;
    private String invoiceNumber;
    private Object customerId;
    private String billingPeriod;
    private double baseAmount;
    private double usageAmount;
    private double dataCharge;
    private double smsCharge;
    private double discount;
    private double tax;
    private double totalAmount;
    private String status;
    private Instant dueDate;
    private Instant generatedDate;
    private InvoiceDetails details;
    private Instant createdAt;
    private Instant updatedAt;
    private List<PaymentView> payments;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
    public Object getCustomerId() { return customerId; }
    public void setCustomerId(Object customerId) { this.customerId = customerId; }
    public String getBillingPeriod() { return billingPeriod; }
    public void setBillingPeriod(String billingPeriod) { this.billingPeriod = billingPeriod; }
    public double getBaseAmount() { return baseAmount; }
    public void setBaseAmount(double baseAmount) { this.baseAmount = baseAmount; }
    public double getUsageAmount() { return usageAmount; }
    public void setUsageAmount(double usageAmount) { this.usageAmount = usageAmount; }
    public double getDataCharge() { return dataCharge; }
    public void setDataCharge(double dataCharge) { this.dataCharge = dataCharge; }
    public double getSmsCharge() { return smsCharge; }
    public void setSmsCharge(double smsCharge) { this.smsCharge = smsCharge; }
    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }
    public double getTax() { return tax; }
    public void setTax(double tax) { this.tax = tax; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getDueDate() { return dueDate; }
    public void setDueDate(Instant dueDate) { this.dueDate = dueDate; }
    public Instant getGeneratedDate() { return generatedDate; }
    public void setGeneratedDate(Instant generatedDate) { this.generatedDate = generatedDate; }
    public InvoiceDetails getDetails() { return details; }
    public void setDetails(InvoiceDetails details) { this.details = details; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public List<PaymentView> getPayments() { return payments; }
    public void setPayments(List<PaymentView> payments) { this.payments = payments; }
}
