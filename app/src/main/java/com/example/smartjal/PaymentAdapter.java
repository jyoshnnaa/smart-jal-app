package com.example.smartjal;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.PaymentViewHolder> {

    private List<PaymentModel> paymentList;

    public PaymentAdapter(List<PaymentModel> paymentList) {
        this.paymentList = paymentList;
    }

    @NonNull
    @Override
    public PaymentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_payment, parent, false);
        return new PaymentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PaymentViewHolder holder, int position) {
        PaymentModel payment = paymentList.get(position);

        // Payment method icon + name
        String paymentMethod = payment.getPaymentMethod();
        holder.tvPaymentMethod.setText(paymentMethod);

        // Set icon based on method
        if ("COD".equalsIgnoreCase(paymentMethod)) {
            holder.tvPaymentMethod.setTextColor(Color.parseColor("#FF9800"));
        } else if ("UPI".equalsIgnoreCase(paymentMethod)) {
            holder.tvPaymentMethod.setTextColor(Color.parseColor("#2196F3"));
        } else if ("CARD".equalsIgnoreCase(paymentMethod)) {
            holder.tvPaymentMethod.setTextColor(Color.parseColor("#9C27B0"));
        }

        // Amount
        holder.tvAmount.setText("₹" + (int) payment.getAmount());

        // Date/Time
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM, yyyy HH:mm", Locale.getDefault());
        String dateTime = sdf.format(new Date(payment.getTimestamp()));
        holder.tvDateTime.setText(dateTime);

        // Order ID (truncated)
        String orderId = payment.getOrderId();
        String shortId = "Order #" + orderId.substring(Math.max(0, orderId.length() - 6));
        holder.tvOrderId.setText(shortId);
    }

    @Override
    public int getItemCount() {
        return paymentList == null ? 0 : paymentList.size();
    }

    static class PaymentViewHolder extends RecyclerView.ViewHolder {
        TextView tvPaymentMethod, tvAmount, tvDateTime, tvOrderId;

        public PaymentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPaymentMethod = itemView.findViewById(R.id.tvPaymentMethod);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
        }
    }
}
