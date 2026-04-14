package com.example.smartjal;

public class Vendor {
    String vendorId;
    String vendorName;
    String vendorType;
    String location;
    String phone;
    String rating;
    int reviewCount;
    boolean isActive;
    String waterType;
    String pricePerCan;
    String deliveryTime;
    String description;

    public Vendor() {}

    public Vendor(String vendorId, String vendorName, String vendorType, String location, 
                  String phone, String rating, int reviewCount, boolean isActive, 
                  String waterType, String pricePerCan, String deliveryTime, String description) {
        this.vendorId = vendorId;
        this.vendorName = vendorName;
        this.vendorType = vendorType;
        this.location = location;
        this.phone = phone;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.isActive = isActive;
        this.waterType = waterType;
        this.pricePerCan = pricePerCan;
        this.deliveryTime = deliveryTime;
        this.description = description;
    }

    public String getVendorId() { return vendorId; }
    public void setVendorId(String vendorId) { this.vendorId = vendorId; }

    public String getVendorName() { return vendorName; }
    public void setVendorName(String vendorName) { this.vendorName = vendorName; }

    public String getVendorType() { return vendorType; }
    public void setVendorType(String vendorType) { this.vendorType = vendorType; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRating() { return rating; }
    public void setRating(String rating) { this.rating = rating; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public String getWaterType() { return waterType; }
    public void setWaterType(String waterType) { this.waterType = waterType; }

    public String getPricePerCan() { return pricePerCan; }
    public void setPricePerCan(String pricePerCan) { this.pricePerCan = pricePerCan; }

    public String getDeliveryTime() { return deliveryTime; }
    public void setDeliveryTime(String deliveryTime) { this.deliveryTime = deliveryTime; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
