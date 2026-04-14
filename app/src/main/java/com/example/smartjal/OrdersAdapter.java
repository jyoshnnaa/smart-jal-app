package com.example.smartjal;

import android.content.Intent;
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
import com.google.firebase.auth.FirebaseAuth;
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

        // 2. Dynamic Status Handling
        String currentStatus = order.getStatus();
        holder.tvStatus.setText(currentStatus.toUpperCase());

        // 3. Show URGENT badge for emergency orders
        if (order.isEmergency()) {
            holder.tvUrgent.setVisibility(View.VISIBLE);
        } else {
            holder.tvUrgent.setVisibility(View.GONE);
        }

        // 4. Modern Status Styling & Logic
        if ("Cancelled".equalsIgnoreCase(currentStatus)) {
            holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF5252")));
            holder.btnCancel.setVisibility(View.GONE);
        } else if ("Delivered".equalsIgnoreCase(currentStatus)) {
            holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
            holder.btnCancel.setVisibility(View.GONE);
        } else if ("out_for_delivery".equalsIgnoreCase(currentStatus)) {
            holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF9800")));
            holder.btnCancel.setVisibility(View.GONE);
        } else {
            holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#2196F3")));
            holder.btnCancel.setVisibility(View.VISIBLE);
        }

        // 5. Backend Reaction: Update Firebase on Click
        holder.btnCancel.setOnClickListener(v -> {
            FirebaseFirestore.getInstance().collection("Orders")
                    .document(FirebaseAuth.getInstance().getCurrentUser().getUid())
                    .collection("userOrders")
                    .document(order.getDocumentId())
                    .update("status", "Cancelled")
                    .addOnSuccessListener(aVoid -> {
                        order.setStatus("Cancelled");
                        notifyItemChanged(position);
                        Toast.makeText(holder.itemView.getContext(), "Order Cancelled Successfully", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(holder.itemView.getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });

        // 6. Card click to open order details
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(holder.itemView.getContext(), OrderDetailActivity.class);
            intent.putExtra("orderId", order.getDocumentId());
            intent.putExtra("ordersUid", FirebaseAuth.getInstance().getCurrentUser().getUid());
            holder.itemView.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return orderList == null ? 0 : orderList.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvQuantity, tvStatus, tvAddress, tvUrgent;
        MaterialButton btnCancel;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.tvType);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvUrgent = itemView.findViewById(R.id.tvUrgent);
            btnCancel = itemView.findViewById(R.id.btnCancel);
        }
    }
}