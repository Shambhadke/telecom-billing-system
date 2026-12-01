package com.nexustel.common.dto;

public class InvoiceDetails {
    private String planName;
    private Double includedDataGB;
    private Double actualDataGB;
    private Double extraDataGB;
    private Double dataRatePerGB;
    private Double includedSms;
    private Double actualSms;
    private Double extraSms;
    private Double taxRate = 0.18;

    public String getPlanName() { return planName; }
    public void setPlanName(String planName) { this.planName = planName; }
    public Double getIncludedDataGB() { return includedDataGB; }
    public void setIncludedDataGB(Double includedDataGB) { this.includedDataGB = includedDataGB; }
    public Double getActualDataGB() { return actualDataGB; }
    public void setActualDataGB(Double actualDataGB) { this.actualDataGB = actualDataGB; }
    public Double getExtraDataGB() { return extraDataGB; }
    public void setExtraDataGB(Double extraDataGB) { this.extraDataGB = extraDataGB; }
    public Double getDataRatePerGB() { return dataRatePerGB; }
    public void setDataRatePerGB(Double dataRatePerGB) { this.dataRatePerGB = dataRatePerGB; }
    public Double getIncludedSms() { return includedSms; }
    public void setIncludedSms(Double includedSms) { this.includedSms = includedSms; }
    public Double getActualSms() { return actualSms; }
    public void setActualSms(Double actualSms) { this.actualSms = actualSms; }
    public Double getExtraSms() { return extraSms; }
    public void setExtraSms(Double extraSms) { this.extraSms = extraSms; }
    public Double getTaxRate() { return taxRate; }
    public void setTaxRate(Double taxRate) { this.taxRate = taxRate; }
}
