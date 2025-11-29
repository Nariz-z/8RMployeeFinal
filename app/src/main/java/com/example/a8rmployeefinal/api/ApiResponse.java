package com.example.a8rmployeefinal.api;

import com.example.a8rmployeefinal.Model.Employee;
import com.google.gson.annotations.SerializedName;

public class ApiResponse {

    @SerializedName("status")
    private String status;

    // CORRECTED: Changed from "status" to "success" to match the PHP script's JSON output.
    @SerializedName("success")
    private boolean success; // CORRECTED: Changed data type from String to boolean.

    @SerializedName("message")
    private String message;

    // Added employee field for get_employee.php response
    @SerializedName("employee")
    private Employee employee;

    // This method is now more idiomatic for a boolean.
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    // Getter and setter for employee
    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }
}