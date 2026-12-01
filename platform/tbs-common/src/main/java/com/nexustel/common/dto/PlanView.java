package com.nexustel.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public class PlanView {
    @JsonProperty("_id")
    private String id;
    private String name;
    private String planCode;
    private double monthlyPrice;
    private double includedData;
    private double includedSms;
    private String callPolicy;
    private double dataOverageRate;
    private double smsOverageRate;
    private String speed;
    private String description;
    private String status;
    private Instant createdAt;
    private Instant updatedAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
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
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
