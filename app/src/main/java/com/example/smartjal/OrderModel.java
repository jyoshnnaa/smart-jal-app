package com.example.smartjal;

import com.google.firebase.firestore.Exclude;

public class OrderModel {
    private String serviceType;
    private String quantity;
    private String status;
    private String address;
    private String userId;
    private Object timestamp; // Using Object to handle Firebase ServerTimestamp

    @Exclude
    private String documentId; // Excluded from Firebase but used for the Cancel button logic

    // Empty constructor required for Firebase
    public OrderModel() {}

    public OrderModel(String serviceType, String quantity, String status, String address, String userId) {
        this.serviceType = serviceType;
        this.quantity = quantity;
        this.status = status;
        this.address = address;
        this.userId = userId;
    }

    // GETTERS (These must match the names used in your Adapter)
    public String getServiceType() { return serviceType; }
    public String getQuantity() { return quantity; }
    public String getStatus() { return status; }
    public String getAddress() { return address; }
    public String getUserId() { return userId; }
    public Object getTimestamp() { return timestamp; }

    @Exclude
    public String getDocumentId() { return documentId; }

    // SETTERS
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }
    public void setQuantity(String quantity) { this.quantity = quantity; }
    public void setStatus(String status) { this.status = status; }
    public void setAddress(String address) { this.address = address; }
    public void setUserId(String userId) { this.userId = userId; }

    @Exclude
    public void setDocumentId(String documentId) { this.documentId = documentId; }
}