package com.example.smartjal;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class OrdersAdapter extends RecyclerView.Adapter<OrdersAdapter.OrderViewHolder> {

    private List<OrderModel> orderList;

    public OrdersAdapter(List<OrderModel> orderList) {
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflates the modern glassmorphism item layout
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        OrderModel order = orderList.get(position);

        // 1. Set Data with Increased Font Sizes (Logic matches XML IDs)
        holder.tvType.setText(order.getServiceType());
        holder.tvQuantity.setText("Quantity: " + order.getQuantity() + " Units");

        // Show Address if available in your OrderModel
        if (order.getAddress() != null && !order.getAddress().isEmpty()) {
            holder.tvAddress.setText("Delivery to: " + order.getAddress());
            holder.tvAddress.setVisibility(View.VISIBLE);
        } else {
            holder.tvAddress.setVisibility(View.GONE);
        }

        // 2. Dynamic Status Handling (Not just showing "Cancelled")
        String currentStatus = order.getStatus(); // Fetches actual status from Firebase
        holder.tvStatus.setText(currentStatus.toUpperCase());

        // 3. Modern Status Styling & Logic
        // We use hex codes that pop against the splash_premium_bg
        if ("Cancelled".equalsIgnoreCase(currentStatus)) {
            holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF5252"))); // Vibrant Red
            holder.btnCancel.setVisibility(View.GONE); // Hide button if already cancelled
        } else if ("Delivered".equalsIgnoreCase(currentStatus)) {
            holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50"))); // Success Green
            holder.btnCancel.setVisibility(View.GONE); // Hide button if already delivered
        } else {
            // Defaulting to PENDING or PROCESSING
            holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#2196F3"))); // Modern Blue
            holder.btnCancel.setVisibility(View.VISIBLE); // Show cancel option for active orders
        }

        // 4. Backend Reaction: Update Firebase on Click
        holder.btnCancel.setOnClickListener(v -> {
            FirebaseFirestore.getInstance().collection("Bookings")
                    .document(order.getDocumentId())
                    .update("status", "Cancelled")
                    .addOnSuccessListener(aVoid -> {
                        // Update local list and notify adapter for instant UI change
                        order.setStatus("Cancelled");
                        notifyItemChanged(position);
                        Toast.makeText(holder.itemView.getContext(), "Order Cancelled Successfully", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(holder.itemView.getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }

    @Override
    public int getItemCount() {
        return orderList == null ? 0 : orderList.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvQuantity, tvStatus, tvAddress;
        MaterialButton btnCancel;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.tvType);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            btnCancel = itemView.findViewById(R.id.btnCancel);
        }
    }
}