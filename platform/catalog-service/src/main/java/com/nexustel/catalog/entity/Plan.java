package com.nexustel.catalog.entity;

import com.nexustel.common.BaseDocument;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "plans")
public class Plan extends BaseDocument {
    @Column(nullable = false)
    private String name;
    @Column(name = "plan_code", nullable = false, unique = true)
    private String planCode;
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(name = "monthly_price", nullable = false, columnDefinition = "numeric(12,2)")
    private double monthlyPrice;
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(name = "included_data", nullable = false, columnDefinition = "numeric(12,2)")
    private double includedData;
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(name = "included_sms", nullable = false, columnDefinition = "numeric(12,2)")
    private double includedSms;
    @Column(name = "call_policy")
    private String callPolicy;
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(name = "data_overage_rate", columnDefinition = "numeric(12,2)")
    private double dataOverageRate;
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(name = "sms_overage_rate", columnDefinition = "numeric(12,2)")
    private double smsOverageRate;
    private String speed;
    @Column(columnDefinition = "text")
    private String description;
    @Column(nullable = false, length = 20)
    private String status;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPlanCode() { return planCode; }
    public void setPlanCode(String planCode) { this.planCode = planCode; }
    public double getMonthlyPrice() { return monthlyPrice; }
    public void setMonthlyPrice(double monthlyPrice) { this.monthlyPrice = monthlyPrice; }
    public double getIncludedData() { return includedData; }
    public void setIncludedData(double includedData) { this.includedData = includedData; }
    public double getIncludedSms() { return includedSms; }
    public void setIncludedSms(double includedSms) { this.includedSms = includedSms; }
    public String getCallPolicy() { return callPolicy; }
    public void setCallPolicy(String callPolicy) { this.callPolicy = callPolicy; }
    public double getDataOverageRate() { return dataOverageRate; }
    public void setDataOverageRate(double dataOverageRate) { this.dataOverageRate = dataOverageRate; }
    public double getSmsOverageRate() { return smsOverageRate; }
    public void setSmsOverageRate(double smsOverageRate) { this.smsOverageRate = smsOverageRate; }
    public String getSpeed() { return speed; }
    public void setSpeed(String speed) { this.speed = speed; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
