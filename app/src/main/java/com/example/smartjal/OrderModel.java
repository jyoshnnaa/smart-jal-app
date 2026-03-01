package com.example.smartjal;

public class OrderModel {
    private String documentId;
    private String serviceType; // Matches BookingActivity
    private String quantity;
    private String status;
    private String address;
    private long timestamp;

    public OrderModel() {} // Required for Firestore

    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }

    public String getQuantity() { return String.valueOf(quantity); }
    public void setQuantity(Object quantity) { this.quantity = String.valueOf(quantity); }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}