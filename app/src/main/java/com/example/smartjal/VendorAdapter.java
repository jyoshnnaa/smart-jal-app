package com.example.smartjal;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class VendorAdapter extends RecyclerView.Adapter<VendorAdapter.VendorViewHolder> {

    List<Vendor> vendors;
    Context context;
    VendorClickListener clickListener;

    public interface VendorClickListener {
        void onVendorClick(Vendor vendor);
        void onBookClick(Vendor vendor);
    }

    public VendorAdapter(List<Vendor> vendors, Context context, VendorClickListener listener) {
        this.vendors = vendors;
        this.context = context;
        this.clickListener = listener;
    }

    @NonNull
    @Override
    public VendorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_vendor, parent, false);
        return new VendorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VendorViewHolder holder, int position) {
        Vendor vendor = vendors.get(position);

        holder.tvVendorName.setText(vendor.getVendorName());
        holder.tvVendorType.setText(vendor.getVendorType());
        holder.tvLocation.setText("📍 " + vendor.getLocation());
        holder.tvPhone.setText("☎️ " + vendor.getPhone());
        holder.tvWaterType.setText(vendor.getWaterType());
        holder.tvPrice.setText("₹" + vendor.getPricePerCan() + "/can");
        holder.tvDelivery.setText("🚚 " + vendor.getDeliveryTime());
        holder.tvRating.setText("⭐ " + vendor.getRating() + " (" + vendor.getReviewCount() + ")");
        holder.tvDescription.setText(vendor.getDescription());

        // Status badge
        if (vendor.isActive()) {
            holder.tvStatus.setText("ACTIVE");
            holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_light));
        } else {
            holder.tvStatus.setText("OFFLINE");
            holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_red_light));
        }

        holder.cardVendor.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onVendorClick(vendor);
            }
        });

        holder.btnBook.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onBookClick(vendor);
            }
        });
    }

    @Override
    public int getItemCount() {
        return vendors.size();
    }

    static class VendorViewHolder extends RecyclerView.ViewHolder {
        TextView tvVendorName, tvVendorType, tvLocation, tvPhone, tvWaterType, tvPrice, tvDelivery, tvRating, tvDescription, tvStatus;
        MaterialCardView cardVendor;
        MaterialButton btnBook;

        public VendorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvVendorName = itemView.findViewById(R.id.tvVendorName);
            tvVendorType = itemView.findViewById(R.id.tvVendorType);
            tvLocation = itemView.findViewById(R.id.tvVendorLocation);
            tvPhone = itemView.findViewById(R.id.tvVendorPhone);
            tvWaterType = itemView.findViewById(R.id.tvVendorWaterType);
            tvPrice = itemView.findViewById(R.id.tvVendorPrice);
            tvDelivery = itemView.findViewById(R.id.tvVendorDelivery);
            tvRating = itemView.findViewById(R.id.tvVendorRating);
            tvDescription = itemView.findViewById(R.id.tvVendorDescription);
            tvStatus = itemView.findViewById(R.id.tvVendorStatus);
            cardVendor = itemView.findViewById(R.id.cardVendor);
            btnBook = itemView.findViewById(R.id.btnBookVendor);
        }
    }
}
