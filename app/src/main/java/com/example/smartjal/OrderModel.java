package com.example.smartjal;

public class OrderModel {

    private String documentId;   // 🔥 Needed for Cancel
    private String address;
    private String type;
    private String status;
    private String quantity;

    public OrderModel() {
        // Required empty constructor for Firestore
    }

    // 🔥 Document ID (for Firestore update)
    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    // Address
    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    // Type
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    // Status
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {   // 🔥 Needed to update UI
        this.status = status;
    }

    // Quantity
    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }
}