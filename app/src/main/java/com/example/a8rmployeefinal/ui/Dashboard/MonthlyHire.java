package com.example.a8rmployeefinal.ui.Dashboard;

public class MonthlyHire {
    private String monthName;
    private String month;
    private int count;

    public MonthlyHire() {
    }

    public MonthlyHire(String monthName, String month, int count) {
        this.monthName = monthName;
        this.month = month;
        this.count = count;
    }

    public String getMonthName() {
        return monthName;
    }

    public void setMonthName(String monthName) {
        this.monthName = monthName;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
}