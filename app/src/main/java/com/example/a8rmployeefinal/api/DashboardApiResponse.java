package com.example.a8rmployeefinal.api;

import com.example.a8rmployeefinal.ui.Dashboard.DashboardData;

public class DashboardApiResponse {
    private boolean success;
    private DashboardData data;
    private String error;

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public DashboardData getData() {
        return data;
    }

    public void setData(DashboardData data) {
        this.data = data;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}