package com.example.smartjal;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.List;

public class OrdersActivity extends AppCompatActivity {

    private RecyclerView ordersRecycler;
    private OrdersAdapter adapter;
    private List<OrderModel> orderList;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    // UI Elements for a clean experience
    private ProgressBar loader;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        // 1. Initialize UI
        ordersRecycler = findViewById(R.id.ordersRecycler);
        loader = findViewById(R.id.loader);
        tvEmpty = findViewById(R.id.tvEmpty);

        ordersRecycler.setLayoutManager(new LinearLayoutManager(this));

        orderList = new ArrayList<>();
        adapter = new OrdersAdapter(orderList);
        ordersRecycler.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // 2. Security Check
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Please login to view orders", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 3. Start fetching data
        fetchOrdersRealtime();
    }

    private void fetchOrdersRealtime() {
        // Show the spinner while loading
        loader.setVisibility(View.VISIBLE);

        String userId = auth.getCurrentUser().getUid();

        // This listener "watches" the database.
        // If a status changes to "Delivered", the app updates instantly!
        db.collection("Bookings")
                .whereEqualTo("userId", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {

                    // Hide spinner as soon as data arrives
                    loader.setVisibility(View.GONE);

                    if (error != null) {
                        Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    orderList.clear();
                    if (value != null) {
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            OrderModel order = doc.toObject(OrderModel.class);
                            if (order != null) {
                                order.setDocumentId(doc.getId());
                                orderList.add(order);
                            }
                        }
                    }

                    adapter.notifyDataSetChanged();

                    // Show "No Orders" text if list is empty
                    if (orderList.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                    } else {
                        tvEmpty.setVisibility(View.GONE);
                    }
                });
    }
}