package com.example.smartjal;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.firestore.FirebaseFirestore;

public class AdminSummaryFragment extends Fragment {

    TextView tvTotalOrders, tvActiveSubs, tvTotalRevenue, tvPendingOrders;
    FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_summary, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvTotalOrders = view.findViewById(R.id.tvTotalOrders);
        tvActiveSubs = view.findViewById(R.id.tvActiveSubscriptions);
        tvTotalRevenue = view.findViewById(R.id.tvTotalRevenue);
        tvPendingOrders = view.findViewById(R.id.tvPendingOrders);

        db = FirebaseFirestore.getInstance();

        fetchStats();
    }

    void fetchStats() {
        // Total Orders Count
        db.collectionGroup("userOrders")
                .addSnapshotListener((value, error) -> {
                    if (value != null) {
                        tvTotalOrders.setText(String.valueOf(value.size()));
                    }
                });

        // Active Subscriptions Count
        db.collectionGroup("Subscriptions")
                .addSnapshotListener((value, error) -> {
                    if (value != null) {
                        int activeSubs = 0;
                        for (var doc : value.getDocuments()) {
                            SubscriptionModel sub = doc.toObject(SubscriptionModel.class);
                            if (sub != null && sub.isActive()) {
                                activeSubs++;
                            }
                        }
                        tvActiveSubs.setText(String.valueOf(activeSubs));
                    }
                });

        // Total Revenue
        db.collectionGroup("userOrders")
                .addSnapshotListener((value, error) -> {
                    if (value != null) {
                        long totalRevenue = 0;
                        for (var doc : value.getDocuments()) {
                            OrderModel order = doc.toObject(OrderModel.class);
                            if (order != null && order.getAmount() > 0) {
                                totalRevenue += order.getAmount();
                            }
                        }
                        tvTotalRevenue.setText("₹" + totalRevenue);
                    }
                });

        // Pending Orders Count
        db.collectionGroup("userOrders")
                .addSnapshotListener((value, error) -> {
                    if (value != null) {
                        int pendingCount = 0;
                        for (var doc : value.getDocuments()) {
                            OrderModel order = doc.toObject(OrderModel.class);
                            if (order != null && "pending".equalsIgnoreCase(order.getStatus())) {
                                pendingCount++;
                            }
                        }
                        tvPendingOrders.setText(String.valueOf(pendingCount));
                    }
                });
    }
}
