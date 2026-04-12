package com.example.smartjal;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class OrdersActivity extends AppCompatActivity {

    RecyclerView ordersRecycler;
    OrderAdapter adapter;

    ArrayList<Order> orderList;

    FirebaseFirestore db;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        // ✅ UI
        ordersRecycler = findViewById(R.id.ordersRecycler);
        ordersRecycler.setLayoutManager(new LinearLayoutManager(this));

        // ✅ List
        orderList = new ArrayList<>();
        adapter = new OrderAdapter(orderList);
        ordersRecycler.setAdapter(adapter);

        // ✅ Firebase
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        // 🔥 Fetch Orders
        db.collection("Bookings")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    List<Order> list = queryDocumentSnapshots.toObjects(Order.class);

                    // 🔥 FIX: convert List → ArrayList
                    orderList.clear();
                    orderList.addAll(list);

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error loading orders", Toast.LENGTH_SHORT).show());
    }
}