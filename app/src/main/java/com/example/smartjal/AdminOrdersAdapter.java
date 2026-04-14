package com.example.smartjal;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminOrdersAdapter extends RecyclerView.Adapter<AdminOrdersAdapter.OrderViewHolder> {

    List<OrderModel> orders;
    Context context;

    public AdminOrdersAdapter(List<OrderModel> orders, Context context) {
        this.orders = orders;
        this.context = context;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        OrderModel order = orders.get(position);

        holder.tvOrderId.setText("Order #" + order.getDocumentId().substring(0, Math.min(8, order.getDocumentId().length())));
        holder.tvType.setText(order.getWaterType() + " • " + order.getServiceType());
        holder.tvQty.setText(order.getQuantity() + " units");
        holder.tvAmount.setText("₹ " + order.getAmount());
        holder.tvStatus.setText(order.getStatus().toUpperCase());

        // Status color coding
        switch (order.getStatus().toLowerCase()) {
            case "pending":
                holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_orange_light));
                break;
            case "confirmed":
                holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_blue_light));
                break;
            case "out_for_delivery":
                holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_purple));
                break;
            case "delivered":
                holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_light));
                break;
            case "cancelled":
                holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_red_light));
                break;
        }

        // Format timestamp
        if (order.getTimestamp() != null) {
            try {
                long timestamp = order.getTimestamp().toDate().getTime();
                String dateStr = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date(timestamp));
                holder.tvTime.setText(dateStr);
            } catch (Exception e) {
                holder.tvTime.setText("Unknown");
            }
        }

        holder.cardOrder.setOnClickListener(v -> {
            Intent intent = new Intent(context, AdminOrderDetailActivity.class);
            intent.putExtra("orderId", order.getDocumentId());
            intent.putExtra("status", order.getStatus());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvType, tvQty, tvAmount, tvStatus, tvTime;
        MaterialCardView cardOrder;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvAdminOrderId);
            tvType = itemView.findViewById(R.id.tvAdminOrderType);
            tvQty = itemView.findViewById(R.id.tvAdminOrderQty);
            tvAmount = itemView.findViewById(R.id.tvAdminOrderAmount);
            tvStatus = itemView.findViewById(R.id.tvAdminOrderStatus);
            tvTime = itemView.findViewById(R.id.tvAdminOrderTime);
            cardOrder = itemView.findViewById(R.id.cardAdminOrder);
        }
    }
}
