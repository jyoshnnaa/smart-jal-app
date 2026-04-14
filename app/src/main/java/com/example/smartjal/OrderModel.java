package com.example.smartjal;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.Timestamp;

public class OrderModel {
    private String serviceType;
    private String waterType;
    private String quantity;
    private String status;
    private String address;
    private String phone;
    private double amount;
    private String userId;
    private String vendorId;
    private String orderId;
    private String paymentMethod;
    private Timestamp timestamp;
    private boolean isEmergency;
    private String deliveryPhotoUrl;
    private double rating;
    private String reviewText;

    @Exclude
    private String documentId;

    public OrderModel() {}

    public OrderModel(String serviceType, String quantity, String status, String address, String userId) {
        this.serviceType = serviceType;
        this.quantity = quantity;
        this.status = status;
        this.address = address;
        this.userId = userId;
        this.isEmergency = false;
        this.deliveryPhotoUrl = "";
        this.rating = 0;
        this.reviewText = "";
    }

    // GETTERS
    public String getServiceType() { return serviceType; }
    public String getWaterType() { return waterType; }
    public String getQuantity() { return quantity; }
    public String getStatus() { return status; }
    public String getAddress() { return address; }
    public String getPhone() { return phone; }
    public double getAmount() { return amount; }
    public String getUserId() { return userId; }
    public String getVendorId() { 
        return vendorId != null ? vendorId : "no_vendor"; 
    }
    public String getOrderId() { return orderId; }
    public String getPaymentMethod() { return paymentMethod; }
    public Timestamp getTimestamp() { return timestamp; }
    public boolean isEmergency() { return isEmergency; }
    public String getDeliveryPhotoUrl() { return deliveryPhotoUrl; }
    public double getRating() { return rating; }
    public String getReviewText() { return reviewText; }

    @Exclude
    public String getDocumentId() { return documentId; }

    // SETTERS
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }
    public void setWaterType(String waterType) { this.waterType = waterType; }
    public void setQuantity(String quantity) { this.quantity = quantity; }
    public void setStatus(String status) { this.status = status; }
    public void setAddress(String address) { this.address = address; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setVendorId(String vendorId) { this.vendorId = vendorId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }
    public void setIsEmergency(boolean isEmergency) { this.isEmergency = isEmergency; }
    public void setDeliveryPhotoUrl(String deliveryPhotoUrl) { this.deliveryPhotoUrl = deliveryPhotoUrl; }
    public void setRating(double rating) { this.rating = rating; }
    public void setReviewText(String reviewText) { this.reviewText = reviewText; }

    @Exclude
    public void setDocumentId(String documentId) { this.documentId = documentId; }
}