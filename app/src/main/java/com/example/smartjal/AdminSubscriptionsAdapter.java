package com.example.smartjal;

import android.content.Context;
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

public class AdminSubscriptionsAdapter extends RecyclerView.Adapter<AdminSubscriptionsAdapter.SubscriptionViewHolder> {

    List<SubscriptionModel> subscriptions;
    Context context;

    public AdminSubscriptionsAdapter(List<SubscriptionModel> subscriptions, Context context) {
        this.subscriptions = subscriptions;
        this.context = context;
    }

    @NonNull
    @Override
    public SubscriptionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_subscription, parent, false);
        return new SubscriptionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubscriptionViewHolder holder, int position) {
        SubscriptionModel sub = subscriptions.get(position);

        holder.tvType.setText(sub.getType() != null ? sub.getType() : "Water");
        holder.tvPlan.setText(sub.getPlan() != null ? sub.getPlan() : "Daily");
        holder.tvQty.setText(sub.getQuantity() + " cans");
        holder.tvStatus.setText(sub.isActive() ? "ACTIVE" : "INACTIVE");
        holder.tvStatus.setTextColor(sub.isActive() ? 
                context.getResources().getColor(android.R.color.holo_green_light) :
                context.getResources().getColor(android.R.color.holo_red_light));

        if (sub.getTimestamp() instanceof Long) {
            long timestamp = (Long) sub.getTimestamp();
            String dateStr = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date(timestamp));
            holder.tvDate.setText("Since: " + dateStr);
        } else if (sub.getTimestamp() != null) {
            try {
                // Handle Firebase Timestamp objects
                long timestamp = ((com.google.firebase.Timestamp) sub.getTimestamp()).toDate().getTime();
                String dateStr = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date(timestamp));
                holder.tvDate.setText("Since: " + dateStr);
            } catch (Exception e) {
                holder.tvDate.setText("Since: Unknown");
            }
        }
    }

    @Override
    public int getItemCount() {
        return subscriptions.size();
    }

    static class SubscriptionViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvPlan, tvQty, tvStatus, tvDate;
        MaterialCardView cardSub;

        public SubscriptionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.tvAdminSubType);
            tvPlan = itemView.findViewById(R.id.tvAdminSubPlan);
            tvQty = itemView.findViewById(R.id.tvAdminSubQty);
            tvStatus = itemView.findViewById(R.id.tvAdminSubStatus);
            tvDate = itemView.findViewById(R.id.tvAdminSubDate);
            cardSub = itemView.findViewById(R.id.cardAdminSub);
        }
    }
}
