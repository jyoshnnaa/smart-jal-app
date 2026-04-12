package com.example.smartjal;

public class Order {

    public String id;        // ✅ ADD THIS
    public String service;
    public String quantity;
    public String address;
    public String status;
    public String userId;

    public Order() {
        // required for Firebase
    }

    public Order(String id, String service, String quantity, String address, String status, String userId) {
        this.id = id;
        this.service = service;
        this.quantity = quantity;
        this.address = address;
        this.status = status;
        this.userId = userId;
    }
}