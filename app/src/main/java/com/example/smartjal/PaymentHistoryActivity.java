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

public class PaymentHistoryActivity extends AppCompatActivity {

    private RecyclerView paymentsRecycler;
    private PaymentAdapter adapter;
    private List<PaymentModel> paymentList;
    private ProgressBar loader;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_history);

        paymentsRecycler = findViewById(R.id.paymentsRecycler);
        loader = findViewById(R.id.loader);
        tvEmpty = findViewById(R.id.tvEmpty);

        paymentsRecycler.setLayoutManager(new LinearLayoutManager(this));
        paymentList = new ArrayList<>();
        adapter = new PaymentAdapter(paymentList);
        paymentsRecycler.setAdapter(adapter);

        fetchPayments();
    }

    private void fetchPayments() {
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
                        android.util.Log.e("PaymentHistoryActivity", "Error fetching payments: " + error.getMessage());
                        tvEmpty.setVisibility(View.VISIBLE);
                        tvEmpty.setText("Error loading payment history. Please try again.");
                        return;
                    }
                    
                    if (value != null) {
                        // Check if collection is empty
                        if (value.isEmpty()) {
                            android.util.Log.d("PaymentHistoryActivity", "No payment history found.");
                            paymentList.clear();
                            adapter.notifyDataSetChanged();
                            tvEmpty.setVisibility(View.VISIBLE);
                            tvEmpty.setText("No payment history yet.");
                            return;
                        }
                        
                        paymentList.clear();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            OrderModel order = doc.toObject(OrderModel.class);
                            if (order != null) {
                                // Create payment model from order
                                long timestamp = System.currentTimeMillis();
                                if (order.getTimestamp() != null) {
                                    try {
                                        timestamp = order.getTimestamp().toDate().getTime();
                                    } catch (Exception e) {
                                        // Fallback to current time if conversion fails
                                    }
                                }
                                PaymentModel payment = new PaymentModel(
                                        doc.getId(),
                                        order.getDocumentId() != null ? order.getDocumentId() : doc.getId(),
                                        order.getAmount(),
                                        "Paid",  // Assume all saved orders are paid
                                        "Paid",
                                        timestamp
                                );
                                paymentList.add(payment);
                            }
                        }
                        adapter.notifyDataSetChanged();
                        tvEmpty.setVisibility(paymentList.isEmpty() ? View.VISIBLE : View.GONE);
                    }
                });
    }
}
