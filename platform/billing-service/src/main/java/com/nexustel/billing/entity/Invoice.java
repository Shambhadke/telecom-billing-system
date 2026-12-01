package com.nexustel.billing.entity;

import com.nexustel.common.BaseDocument;
import com.nexustel.common.dto.InvoiceDetails;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Table(name = "invoices")
public class Invoice extends BaseDocument {
    @Column(name = "invoice_number", nullable = false, unique = true)
    private String invoiceNumber;
    @Column(name = "customer_id", nullable = false, length = 24)
    private String customerId;
    @Column(name = "billing_period", nullable = false, length = 10)
    private String billingPeriod;
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(name = "base_amount", nullable = false, columnDefinition = "numeric(14,2)")
    private double baseAmount;
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(name = "usage_amount", columnDefinition = "numeric(14,2)")
    private double usageAmount;
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(name = "data_charge", columnDefinition = "numeric(14,2)")
    private double dataCharge;
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(name = "sms_charge", columnDefinition = "numeric(14,2)")
    private double smsCharge;
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(columnDefinition = "numeric(14,2)")
    private double discount;
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(columnDefinition = "numeric(14,2)")
    private double tax;
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(name = "total_amount", nullable = false, columnDefinition = "numeric(14,2)")
    private double totalAmount;
    @Column(nullable = false, length = 20)
    private String status;
    @Column(name = "due_date", nullable = false)
    private Instant dueDate;
    @Column(name = "generated_date")
    private Instant generatedDate;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private InvoiceDetails details;

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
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
}
