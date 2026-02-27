package com.example.smartjal;

import android.graphics.Color;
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

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);

        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {

        OrderModel order = orderList.get(position);

        holder.type.setText("Type: " + order.getType());
        holder.quantity.setText("Quantity: " + order.getQuantity());
        holder.status.setText(order.getStatus());

        // 🔥 Badge background color logic
        if ("Cancelled".equals(order.getStatus())) {

            holder.status.setBackgroundColor(Color.RED);
            holder.status.setTextColor(Color.WHITE);
            holder.btnCancel.setVisibility(View.GONE);

        }
        else if ("Delivered".equals(order.getStatus())) {

            holder.status.setBackgroundColor(Color.GREEN);
            holder.status.setTextColor(Color.WHITE);
            holder.btnCancel.setVisibility(View.GONE);

        }
        else { // Pending

            holder.status.setBackgroundColor(Color.parseColor("#2196F3"));
            holder.status.setTextColor(Color.WHITE);
            holder.btnCancel.setVisibility(View.VISIBLE);
        }

        // 🔥 Cancel button click logic
        holder.btnCancel.setOnClickListener(v -> {

            FirebaseFirestore.getInstance()
                    .collection("Bookings")
                    .document(order.getDocumentId())
                    .update("status", "Cancelled")
                    .addOnSuccessListener(unused -> {

                        order.setStatus("Cancelled");
                        notifyItemChanged(position);

                        Toast.makeText(
                                holder.itemView.getContext(),
                                "Order Cancelled",
                                Toast.LENGTH_SHORT
                        ).show();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(
                                    holder.itemView.getContext(),
                                    "Failed to Cancel",
                                    Toast.LENGTH_SHORT
                            ).show());
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {

        TextView type, quantity, status;
        Button btnCancel;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);

            type = itemView.findViewById(R.id.tvType);
            quantity = itemView.findViewById(R.id.tvQuantity);
            status = itemView.findViewById(R.id.tvStatus);
            btnCancel = itemView.findViewById(R.id.btnCancel);
        }
    }
}