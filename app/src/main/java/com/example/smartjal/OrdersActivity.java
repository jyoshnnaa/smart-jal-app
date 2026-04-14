package com.example.smartjal;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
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
    private ProgressBar loader;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        ordersRecycler = findViewById(R.id.ordersRecycler);
        loader = findViewById(R.id.loader);
        tvEmpty = findViewById(R.id.tvEmpty);

        ordersRecycler.setLayoutManager(new LinearLayoutManager(this));
        orderList = new ArrayList<>();
        adapter = new OrdersAdapter(orderList);
        ordersRecycler.setAdapter(adapter);

        fetchOrders();
    }

    private void fetchOrders() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        loader.setVisibility(View.VISIBLE);

        FirebaseFirestore.getInstance().collection("Orders")
                .document(uid)
                .collection("userOrders")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    loader.setVisibility(View.GONE);
                    
                    if (error != null) {
                        android.util.Log.e("OrdersActivity", "Error fetching orders: " + error.getMessage());
                        tvEmpty.setVisibility(View.VISIBLE);
                        tvEmpty.setText("Error loading orders. Please try again.");
                        return;
                    }
                    
                    if (value != null) {
                        // Check if collection is empty
                        if (value.isEmpty()) {
                            android.util.Log.d("OrdersActivity", "No orders found.");
                            orderList.clear();
                            adapter.notifyDataSetChanged();
                            tvEmpty.setVisibility(View.VISIBLE);
                            tvEmpty.setText("No orders yet. Start your first order!");
                            return;
                        }
                        
                        orderList.clear();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            OrderModel model = doc.toObject(OrderModel.class);
                            if (model != null) {
                                model.setDocumentId(doc.getId());
                                orderList.add(model);
                            }
                        }
                        adapter.notifyDataSetChanged();
                        tvEmpty.setVisibility(orderList.isEmpty() ? View.VISIBLE : View.GONE);
                    }
                });
    }
}