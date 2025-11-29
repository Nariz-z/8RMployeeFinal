package com.example.a8rmployeefinal.ui.Modifications; // Or wherever your models are located

import com.google.gson.annotations.SerializedName;

public class ModificationsLog {

    // CORRECTED: Changed from "user" to match the database column "user_name"
    @SerializedName("user_name")
    private String user;

    // This one was already correct
    @SerializedName("action_type")
    private String actionType;

    // CORRECTED: Changed from "timestamp" to match the database column "created_at"
    @SerializedName("created_at")
    private String timestamp;

    // This one was already correct
    @SerializedName("description")
    private String description;

    // --- Getters (These do NOT need to change) ---
    public String getUser() {
        return user;
    }

    public String getActionType() {
        return actionType;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getDescription() {
        return description;
    }
}