package com.example.smartjal;

public class PaymentModel {
    private String paymentId;
    private String orderId;
    private double amount;
    private String paymentMethod;
    private String paymentStatus;
    private long timestamp;

    public PaymentModel() {}

    public PaymentModel(String paymentId, String orderId, double amount, String paymentMethod, String paymentStatus, long timestamp) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.timestamp = timestamp;
    }

    // Getters
    public String getPaymentId() { return paymentId; }
    public String getOrderId() { return orderId; }
    public double getAmount() { return amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public long getTimestamp() { return timestamp; }

    // Setters
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
