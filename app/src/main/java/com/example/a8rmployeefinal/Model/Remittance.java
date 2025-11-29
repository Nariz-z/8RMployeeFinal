package com.example.a8rmployeefinal.Model;

import com.google.gson.annotations.SerializedName;

public class Remittance {
    @SerializedName("employee_name") private String employeeName;
    @SerializedName("remittance_no") private String remittanceNo;
    @SerializedName("status") private String status;
    @SerializedName("remittance_type") private String remittanceType;
    @SerializedName("month_covered") private String monthCovered;
    @SerializedName("amount") private String amount;
    @SerializedName("email") private String email;

    public String getEmployeeName() { return employeeName; }
    public String getRemittanceNo() { return remittanceNo; }
    public String getStatus() { return status; }
    public String getRemittanceType() { return remittanceType; }
    public String getMonthCovered() { return monthCovered; }
    public String getAmount() { return amount; }
    public String getEmail() { return email; }
}