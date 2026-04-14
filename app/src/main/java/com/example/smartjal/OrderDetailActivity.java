package com.example.smartjal;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Picasso;

import java.util.HashMap;
import java.util.Map;

public class OrderDetailActivity extends AppCompatActivity {

    private TextView tvOrderId, tvOrderType, tvOrderAmount, tvOrderAddress, tvOrderPhone;
    private LinearLayout llTimeline;
    private MaterialCardView cardDeliveryPhoto;
    private ImageView imgDeliveryPhoto;
    private MaterialButton btnUploadPhoto;
    private MaterialCardView cardRating;
    private RatingBar ratingBar;
    private EditText etReview;
    private MaterialButton btnSubmitReview;

    private String orderId;
    private String userId;
    private OrderModel currentOrder;

    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        // Get intent data
        orderId = getIntent().getStringExtra("orderId");
        userId = getIntent().getStringExtra("ordersUid");

        // Initialize UI
        initializeViews();

        // Load order data
        loadOrderDetails();
    }

    private void initializeViews() {
        tvOrderId = findViewById(R.id.tvOrderId);
        tvOrderType = findViewById(R.id.tvOrderType);
        tvOrderAmount = findViewById(R.id.tvOrderAmount);
        tvOrderAddress = findViewById(R.id.tvOrderAddress);
        tvOrderPhone = findViewById(R.id.tvOrderPhone);
        llTimeline = findViewById(R.id.llTimeline);
        cardDeliveryPhoto = findViewById(R.id.cardDeliveryPhoto);
        imgDeliveryPhoto = findViewById(R.id.imgDeliveryPhoto);
        btnUploadPhoto = findViewById(R.id.btnUploadPhoto);
        cardRating = findViewById(R.id.cardRating);
        ratingBar = findViewById(R.id.ratingBar);
        etReview = findViewById(R.id.etReview);
        btnSubmitReview = findViewById(R.id.btnSubmitReview);

        // Setup photo upload button
        btnUploadPhoto.setOnClickListener(v -> openGallery());

        // Setup review submit button
        btnSubmitReview.setOnClickListener(v -> submitReview());
    }

    private void loadOrderDetails() {
        FirebaseFirestore.getInstance()
                .collection("Orders")
                .document(userId)
                .collection("userOrders")
                .document(orderId)
                .addSnapshotListener((snapshot, error) -> {
                    if (snapshot != null && snapshot.exists()) {
                        currentOrder = snapshot.toObject(OrderModel.class);
                        if (currentOrder != null) {
                            currentOrder.setDocumentId(orderId);
                            displayOrderDetails();
                            buildTrackingTimeline();
                            checkAndDisplayPhoto();
                            checkAndDisplayReview();
                        }
                    }
                });
    }

    private void displayOrderDetails() {
        tvOrderId.setText("Order #" + orderId.substring(Math.max(0, orderId.length() - 8)));
        tvOrderType.setText(currentOrder.getWaterType() != null ? currentOrder.getWaterType() : currentOrder.getServiceType());
        tvOrderAmount.setText("₹" + (int)currentOrder.getAmount());
        tvOrderAddress.setText(currentOrder.getAddress());
        tvOrderPhone.setText(currentOrder.getPhone());
    }

    private void buildTrackingTimeline() {
        String status = currentOrder.getStatus();
        llTimeline.removeAllViews();

        // Step 1: Order Placed (always completed)
        addTimelineStep("Order Placed", "Order has been received", true, status);

        // Step 2: Confirmed (completed if not pending)
        boolean step2Completed = !("pending".equalsIgnoreCase(status));
        addTimelineStep("Confirmed", "Order has been confirmed", step2Completed, status);

        // Step 3: Out for Delivery
        boolean step3Completed = "out_for_delivery".equalsIgnoreCase(status) || "delivered".equalsIgnoreCase(status);
        addTimelineStep("Out for Delivery", "Driver is on the way", step3Completed, status);

        // Step 4: Delivered
        boolean step4Completed = "delivered".equalsIgnoreCase(status);
        addTimelineStep("Delivered", "Order has been delivered", step4Completed, status);

        // Show cancel button only if pending
        MaterialButton btnCancelOrder = findViewById(R.id.btnCancelOrder);
        if ("pending".equalsIgnoreCase(status)) {
            btnCancelOrder.setVisibility(View.VISIBLE);
            btnCancelOrder.setOnClickListener(v -> cancelOrder());
        } else {
            btnCancelOrder.setVisibility(View.GONE);
        }
    }

    private void addTimelineStep(String title, String description, boolean isCompleted, String currentStatus) {
        LinearLayout stepLayout = new LinearLayout(this);
        stepLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        stepLayout.setOrientation(LinearLayout.HORIZONTAL);
        stepLayout.setPadding(0, 12, 0, 12);

        // Circle indicator
        View circle = new View(this);
        LinearLayout.LayoutParams circleParams = new LinearLayout.LayoutParams(40, 40);
        circleParams.setMargins(0, 0, 16, 0);
        circle.setLayoutParams(circleParams);

        GradientDrawable circleDrawable = new GradientDrawable();
        circleDrawable.setShape(GradientDrawable.OVAL);
        if (isCompleted) {
            circleDrawable.setColor(Color.parseColor("#0077B6"));
        } else {
            circleDrawable.setColor(Color.parseColor("#BDBDBD"));
        }
        circle.setBackground(circleDrawable);

        // Text layout
        LinearLayout textLayout = new LinearLayout(this);
        textLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        textLayout.setOrientation(LinearLayout.VERTICAL);

        // Title
        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextSize(16);
        tvTitle.setTextColor(Color.parseColor("#000000"));
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        textLayout.addView(tvTitle);

        // Description
        TextView tvDesc = new TextView(this);
        tvDesc.setText(description);
        tvDesc.setTextSize(13);
        tvDesc.setTextColor(Color.parseColor("#666666"));
        LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        descParams.setMarginStart(0);
        tvDesc.setLayoutParams(descParams);
        textLayout.addView(tvDesc);

        stepLayout.addView(circle);
        stepLayout.addView(textLayout);

        llTimeline.addView(stepLayout);
    }

    private void checkAndDisplayPhoto() {
        String photoUrl = currentOrder.getDeliveryPhotoUrl();

        if (photoUrl != null && !photoUrl.isEmpty()) {
            // Photo exists, show it
            imgDeliveryPhoto.setVisibility(View.VISIBLE);
            btnUploadPhoto.setVisibility(View.GONE);
            Picasso.get().load(photoUrl).into(imgDeliveryPhoto);
        } else {
            // No photo
            if ("delivered".equalsIgnoreCase(currentOrder.getStatus())) {
                // Delivered but no photo, show upload option
                imgDeliveryPhoto.setVisibility(View.GONE);
                btnUploadPhoto.setVisibility(View.VISIBLE);
                btnUploadPhoto.setText("Upload Delivery Photo");
            } else if ("pending".equalsIgnoreCase(currentOrder.getStatus()) ||
                       "out_for_delivery".equalsIgnoreCase(currentOrder.getStatus())) {
                // Allow upload before delivery
                imgDeliveryPhoto.setVisibility(View.GONE);
                btnUploadPhoto.setVisibility(View.VISIBLE);
                btnUploadPhoto.setText("Upload Delivery Photo");
            } else {
                cardDeliveryPhoto.setVisibility(View.GONE);
            }
        }
    }

    private void checkAndDisplayReview() {
        if ("delivered".equalsIgnoreCase(currentOrder.getStatus())) {
            cardRating.setVisibility(View.VISIBLE);

            if (currentOrder.getRating() > 0) {
                // Review already submitted
                ratingBar.setRating((float) currentOrder.getRating());
                etReview.setText(currentOrder.getReviewText());
                ratingBar.setEnabled(false);
                etReview.setEnabled(false);
                btnSubmitReview.setEnabled(false);
                btnSubmitReview.setText("Review Submitted");
            } else {
                // Allow review submission
                ratingBar.setEnabled(true);
                etReview.setEnabled(true);
                btnSubmitReview.setEnabled(true);
            }
        } else {
            cardRating.setVisibility(View.GONE);
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            uploadPhotoToFirebase();
        }
    }

    private void uploadPhotoToFirebase() {
        if (selectedImageUri == null) return;

        btnUploadPhoto.setEnabled(false);
        btnUploadPhoto.setText("Uploading...");

        StorageReference storageRef = FirebaseStorage.getInstance()
                .getReference("deliveryPhotos/" + userId + "/" + orderId + "/proof.jpg");

        storageRef.putFile(selectedImageUri)
                .addOnSuccessListener(taskSnapshot -> {
                    // Get download URL
                    storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                        // Save URL to Firestore
                        FirebaseFirestore.getInstance()
                                .collection("Orders")
                                .document(userId)
                                .collection("userOrders")
                                .document(orderId)
                                .update("deliveryPhotoUrl", uri.toString())
                                .addOnSuccessListener(v -> {
                                    Toast.makeText(this, "Photo uploaded successfully", Toast.LENGTH_SHORT).show();
                                    btnUploadPhoto.setEnabled(true);
                                    btnUploadPhoto.setText("Upload Delivery Photo");
                                    // Reload to show the photo
                                    loadOrderDetails();
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(this, "Failed to save photo URL", Toast.LENGTH_SHORT).show();
                                    btnUploadPhoto.setEnabled(true);
                                    btnUploadPhoto.setText("Upload Delivery Photo");
                                });
                    });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnUploadPhoto.setEnabled(true);
                    btnUploadPhoto.setText("Upload Delivery Photo");
                });
    }

    private void submitReview() {
        float rating = ratingBar.getRating();
        String review = etReview.getText().toString().trim();

        if (rating == 0) {
            Toast.makeText(this, "Please provide a rating", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> reviewData = new HashMap<>();
        reviewData.put("rating", rating);
        reviewData.put("reviewText", review);
        reviewData.put("timestamp", System.currentTimeMillis());

        FirebaseFirestore.getInstance()
                .collection("Orders")
                .document(userId)
                .collection("userOrders")
                .document(orderId)
                .update(reviewData)
                .addOnSuccessListener(v -> {
                    Toast.makeText(this, "Thank you for your feedback!", Toast.LENGTH_SHORT).show();
                    // Disable rating controls
                    ratingBar.setEnabled(false);
                    etReview.setEnabled(false);
                    btnSubmitReview.setEnabled(false);
                    btnSubmitReview.setText("Review Submitted");
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to submit review: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void cancelOrder() {
        FirebaseFirestore.getInstance()
                .collection("Orders")
                .document(userId)
                .collection("userOrders")
                .document(orderId)
                .update("status", "Cancelled")
                .addOnSuccessListener(v -> {
                    Toast.makeText(this, "Order cancelled successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to cancel order: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
