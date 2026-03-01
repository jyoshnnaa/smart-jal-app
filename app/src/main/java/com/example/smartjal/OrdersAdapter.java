package com.example.smartjal;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.List;

public class OrdersAdapter extends RecyclerView.Adapter<OrdersAdapter.OrderViewHolder> {

    List<OrderModel> orderList;

    public OrdersAdapter(List<OrderModel> orderList) {
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        OrderModel order = orderList.get(position);

        holder.type.setText(order.getServiceType());
        holder.quantity.setText("Quantity: " + order.getQuantity());
        holder.status.setText(order.getStatus().toUpperCase());

        // Dynamic Styling based on Status
        int statusColor;
        if ("Cancelled".equalsIgnoreCase(order.getStatus())) {
            statusColor = Color.parseColor("#FF5252"); // Red
            holder.btnCancel.setVisibility(View.GONE);
        } else if ("Delivered".equalsIgnoreCase(order.getStatus())) {
            statusColor = Color.parseColor("#4CAF50"); // Green
            holder.btnCancel.setVisibility(View.GONE);
        } else {
            statusColor = Color.parseColor("#2196F3"); // Blue (Pending)
            holder.btnCancel.setVisibility(View.VISIBLE);
        }

        // Apply colors to the indicator and badge
        holder.statusIndicator.setBackgroundColor(statusColor);
        GradientDrawable badge = new GradientDrawable();
        badge.setColor(statusColor);
        badge.setCornerRadius(20f);
        holder.status.setBackground(badge);

        holder.btnCancel.setOnClickListener(v -> {
            FirebaseFirestore.getInstance().collection("Bookings")
                    .document(order.getDocumentId())
                    .update("status", "Cancelled")
                    .addOnSuccessListener(aVoid -> {
                        order.setStatus("Cancelled");
                        notifyItemChanged(position);
                        Toast.makeText(holder.itemView.getContext(), "Order Cancelled", Toast.LENGTH_SHORT).show();
                    });
        });
    }

    @Override
    public int getItemCount() { return orderList.size(); }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView type, quantity, status;
        View statusIndicator;
        Button btnCancel;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            type = itemView.findViewById(R.id.tvType);
            quantity = itemView.findViewById(R.id.tvQuantity);
            status = itemView.findViewById(R.id.tvStatus);
            statusIndicator = itemView.findViewById(R.id.statusIndicator);
            btnCancel = itemView.findViewById(R.id.btnCancel);
        }
    }
}