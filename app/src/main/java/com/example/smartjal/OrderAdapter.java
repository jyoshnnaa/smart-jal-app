package com.example.smartjal;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    ArrayList<Order> list;

    public OrderAdapter(ArrayList<Order> list) {
        this.list = list;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtService, txtQuantity, txtAddress, txtStatus;

        public ViewHolder(View itemView) {
            super(itemView);

            txtService = itemView.findViewById(R.id.txtService);
            txtQuantity = itemView.findViewById(R.id.txtQuantity);
            txtAddress = itemView.findViewById(R.id.txtAddress);
            txtStatus = itemView.findViewById(R.id.txtStatus);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.order_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        Order order = list.get(position);

        holder.txtService.setText(order.service);
        holder.txtQuantity.setText("Qty: " + order.quantity);
        holder.txtAddress.setText(order.address);
        holder.txtStatus.setText(order.status);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}