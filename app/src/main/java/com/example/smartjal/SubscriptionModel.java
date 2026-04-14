package com.example.smartjal;

public class SubscriptionModel {
    String type;
    String plan;
    long quantity;
    boolean active;
    Object timestamp;

    public SubscriptionModel() {}

    public SubscriptionModel(String type, String plan, long quantity, boolean active, Object timestamp) {
        this.type = type;
        this.plan = plan;
        this.quantity = quantity;
        this.active = active;
        this.timestamp = timestamp;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPlan() {
        return plan;
    }

    public void setPlan(String plan) {
        this.plan = plan;
    }

    public long getQuantity() {
        return quantity;
    }

    public void setQuantity(long quantity) {
        this.quantity = quantity;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Object getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Object timestamp) {
        this.timestamp = timestamp;
    }
}
