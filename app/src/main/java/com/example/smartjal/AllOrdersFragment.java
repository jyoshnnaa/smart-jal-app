package com.example.smartjal;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class AllOrdersFragment extends Fragment {

    RecyclerView rvOrders;
    ProgressBar loader;
    TextView tvEmpty;
    AdminOrdersAdapter adapter;
    List<OrderModel> ordersList = new ArrayList<>();
    FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_all_orders, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvOrders = view.findViewById(R.id.rvAllOrders);
        loader = view.findViewById(R.id.loaderOrders);
        tvEmpty = view.findViewById(R.id.tvEmptyOrders);

        db = FirebaseFirestore.getInstance();

        adapter = new AdminOrdersAdapter(ordersList, getContext());
        rvOrders.setLayoutManager(new LinearLayoutManager(getContext()));
        rvOrders.setAdapter(adapter);

        fetchAllOrders();
    }

    void fetchAllOrders() {
        // Query all orders from all users using collection group query
        db.collectionGroup("userOrders")
                .addSnapshotListener((value, error) -> {
                    loader.setVisibility(View.GONE);
                    
                    if (error != null) {
                        android.util.Log.e("AllOrdersFragment", "Error fetching all orders: " + error.getMessage());
                        tvEmpty.setVisibility(View.VISIBLE);
                        tvEmpty.setText("Error loading orders. Please try again.");
                        return;
                    }
                    
                    if (value != null) {
                        // Check if collection is empty
                        if (value.isEmpty()) {
                            android.util.Log.d("AllOrdersFragment", "No orders found in system.");
                            ordersList.clear();
                            adapter.notifyDataSetChanged();
                            tvEmpty.setVisibility(View.VISIBLE);
                            tvEmpty.setText("No orders in the system yet.");
                            return;
                        }
                        
                        ordersList.clear();
                        // Convert to list and sort manually
                        for (var doc : value.getDocuments()) {
                            OrderModel order = doc.toObject(OrderModel.class);
                            if (order != null) {
                                order.setDocumentId(doc.getId());
                                ordersList.add(order);
                            }
                        }
                        // Sort by timestamp descending
                        ordersList.sort((o1, o2) -> {
                            long t1 = 0;
                            if (o1.getTimestamp() != null) {
                                try {
                                    t1 = o1.getTimestamp().toDate().getTime();
                                } catch (Exception e) {
                                    t1 = 0;
                                }
                            }
                            long t2 = 0;
                            if (o2.getTimestamp() != null) {
                                try {
                                    t2 = o2.getTimestamp().toDate().getTime();
                                } catch (Exception e) {
                                    t2 = 0;
                                }
                            }
                            return Long.compare(t2, t1);
                        });
                        adapter.notifyDataSetChanged();
                        tvEmpty.setVisibility(ordersList.isEmpty() ? View.VISIBLE : View.GONE);
                    }
                });
    }
}
