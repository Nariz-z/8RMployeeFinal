package com.example.a8rmployeefinal.Model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "contribution_table",
        foreignKeys = @ForeignKey(entity = Employee.class,
                parentColumns = "id",
                childColumns = "employeeOwnerId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index(value = "employeeOwnerId")})
public class Contribution {

    @PrimaryKey(autoGenerate = true)
    private int id;

    // This correctly links the contribution to an Employee
    private int employeeOwnerId;

    // 'name' has been renamed to 'type' for clarity
    private String type; // e.g., "SSS", "Pag-IBIG", "Philhealth"

    // 'amount' is now a double for correct currency handling
    private double amount;

    // --- Constructor ---
    // The constructor is now simpler and matches the class's responsibility
    public Contribution(int employeeOwnerId, String type, double amount) {
        this.employeeOwnerId = employeeOwnerId;
        this.type = type;
        this.amount = amount;
    }

    // --- Getters and Setters ---
    // Room and your app will use these to access the data
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getEmployeeOwnerId() {
        return employeeOwnerId;
    }

    public void setEmployeeOwnerId(int employeeOwnerId) {
        this.employeeOwnerId = employeeOwnerId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }
}