package com.example.smartjal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class VendorActivity extends AppCompatActivity implements VendorAdapter.VendorClickListener {

    RecyclerView recyclerView;
    List<Vendor> vendorList;
    VendorAdapter adapter;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vendor);

        recyclerView = findViewById(R.id.recyclerOrders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        vendorList = new ArrayList<>();
        adapter = new VendorAdapter(vendorList, this, this);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        // Create demo vendors if collection is empty, then load
        checkAndCreateDemoVendors();
    }

    void loadVendors() {
        db.collection("Vendors")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(VendorActivity.this, "Error loading vendors: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        android.util.Log.e("VendorActivity", "Firestore Error: " + error.getMessage());
                        return;
                    }
                    
                    if (value != null) {
                        // Check if there are any documents
                        if (value.isEmpty()) {
                            // No vendors in collection - don't clear, show placeholder message
                            if (vendorList.isEmpty()) {
                                Toast.makeText(VendorActivity.this, "No vendors available. Creating demo vendors...", Toast.LENGTH_SHORT).show();
                                createDemoVendors();
                            }
                            adapter.notifyDataSetChanged();
                            return;
                        }
                        
                        // Clear and update list only if there's actual new data
                        vendorList.clear();
                        for (var doc : value.getDocuments()) {
                            Vendor vendor = doc.toObject(Vendor.class);
                            if (vendor != null) {
                                vendor.setVendorId(doc.getId());
                                vendorList.add(vendor);
                            }
                        }
                        adapter.notifyDataSetChanged();
                        
                        // Only show toast if we successfully loaded vendors
                        if (!vendorList.isEmpty()) {
                            android.util.Log.d("VendorActivity", "Successfully loaded " + vendorList.size() + " vendors");
                        }
                    }
                });
    }

    void checkAndCreateDemoVendors() {
        // Check if vendors collection exists and has data
        db.collection("Vendors").limit(1).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().isEmpty()) {
                // Create 10 demo vendors
                createDemoVendors();
                // Start listener after delay to ensure data is written
                recyclerView.postDelayed(this::loadVendors, 1500);
            } else if (task.isSuccessful()) {
                // Vendors already exist, just load them
                loadVendors();
            }
        });
    }

    void createDemoVendors() {
        String[][] demoData = {
            // {name, type, location, phone, rating, reviews, water, price, delivery, description}
            {"AquaPure Supply", "Premium Supplier", "Downtown", "9876543210", "4.8", "142", "Mineral Water", "40", "30 mins", "Quality purified water with home delivery"},
            {"Crystal Clear Waters", "Standard Supplier", "Westside", "9765432109", "4.5", "98", "Spring Water", "35", "45 mins", "Crystal clear water at affordable prices"},
            {"Himalayan Fresh", "Premium Supplier", "Eastside", "9654321098", "4.9", "287", "Himalayan Water", "50", "25 mins", "Best rated water service in the city"},
            {"Pure Drop Delivery", "Standard Supplier", "Northside", "9543210987", "4.3", "65", "Filtered Water", "30", "60 mins", "Economic water delivery for families"},
            {"Spring Valley Water", "Premium Supplier", "Central Park", "9432109876", "4.6", "156", "Spring Water", "45", "35 mins", "Natural fresh spring water daily"},
            {"Quick Water Supply", "FastDelivery", "Southside", "9321098765", "4.4", "89", "Mineral Water", "42", "20 mins", "Fastest water delivery in city limits"},
            {"Fresh Life Waters", "Eco-Friendly", "Green Valley", "9210987654", "4.7", "203", "Eco-Filtered Water", "38", "40 mins", "Environmentally sustainable water service"},
            {"Premium Aqua Plus", "Luxury Brand", "Uptown", "9109876543", "4.9", "324", "Premium Water", "60", "15 mins", "Ultra premium water for discerning customers"},
            {"City Water Mart", "Retail Chain", "Market Area", "9098765432", "4.2", "112", "Standard Water", "32", "50 mins", "Convenient water supply for everyone"},
            {"Express H2O", "Express Service", "Airport Area", "9987654321", "4.5", "178", "Mineral Water", "43", "25 mins", "24/7 water delivery on-demand service"}
        };

        for (int i = 0; i < demoData.length; i++) {
            String[] data = demoData[i];
            Vendor vendor = new Vendor(
                    "vendor_" + i,
                    data[0], // name
                    data[1], // type
                    data[2], // location
                    data[3], // phone
                    data[4], // rating
                    Integer.parseInt(data[5]), // reviews
                    true, // isActive
                    data[6], // water type
                    data[7], // price
                    data[8], // delivery
                    data[9]  // description
            );

            db.collection("Vendors")
                    .document("vendor_" + i)
                    .set(vendor)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Demo vendor added", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    @Override
    public void onVendorClick(Vendor vendor) {
        // Show toast with vendor details
        Toast.makeText(this, "Selected: " + vendor.getVendorName(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBookClick(Vendor vendor) {
        // Navigate to booking activity with vendor info
        Intent intent = new Intent(this, BookingActivity.class);
        intent.putExtra("vendorId", vendor.getVendorId());
        intent.putExtra("vendorName", vendor.getVendorName());
        intent.putExtra("vendorLocation", vendor.getLocation());
        intent.putExtra("vendorPhone", vendor.getPhone());
        intent.putExtra("waterType", vendor.getWaterType());
        intent.putExtra("price", vendor.getPricePerCan());
        startActivity(intent);
    }
}