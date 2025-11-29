package com.example.a8rmployeefinal.ui.Dashboard;

import java.util.List;

public class DashboardData {
    private int activeCount;
    private int archivedCount;
    private int totalEmployees;
    private int recentHires;
    private List<MonthlyHire> monthlyHires;

    public DashboardData() {
    }

    public DashboardData(int activeCount, int archivedCount, int totalEmployees,
                         int recentHires, List<MonthlyHire> monthlyHires) {
        this.activeCount = activeCount;
        this.archivedCount = archivedCount;
        this.totalEmployees = totalEmployees;
        this.recentHires = recentHires;
        this.monthlyHires = monthlyHires;
    }

    public int getActiveCount() {
        return activeCount;
    }

    public void setActiveCount(int activeCount) {
        this.activeCount = activeCount;
    }

    public int getArchivedCount() {
        return archivedCount;
    }

    public void setArchivedCount(int archivedCount) {
        this.archivedCount = archivedCount;
    }

    public int getTotalEmployees() {
        return totalEmployees;
    }

    public void setTotalEmployees(int totalEmployees) {
        this.totalEmployees = totalEmployees;
    }

    public int getRecentHires() {
        return recentHires;
    }

    public void setRecentHires(int recentHires) {
        this.recentHires = recentHires;
    }

    public List<MonthlyHire> getMonthlyHires() {
        return monthlyHires;
    }

    public void setMonthlyHires(List<MonthlyHire> monthlyHires) {
        this.monthlyHires = monthlyHires;
    }
}
