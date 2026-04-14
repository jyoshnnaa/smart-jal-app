package com.example.smartjal;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class AllSubscriptionsFragment extends Fragment {

    RecyclerView rvSubscriptions;
    ProgressBar loader;
    TextView tvEmpty;
    AdminSubscriptionsAdapter adapter;
    List<SubscriptionModel> subscriptionsList = new ArrayList<>();
    FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_all_subscriptions, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvSubscriptions = view.findViewById(R.id.rvAllSubscriptions);
        loader = view.findViewById(R.id.loaderSubscriptions);
        tvEmpty = view.findViewById(R.id.tvEmptySubscriptions);

        db = FirebaseFirestore.getInstance();

        adapter = new AdminSubscriptionsAdapter(subscriptionsList, getContext());
        rvSubscriptions.setLayoutManager(new LinearLayoutManager(getContext()));
        rvSubscriptions.setAdapter(adapter);

        fetchAllSubscriptions();
    }

    void fetchAllSubscriptions() {
        // Query all subscriptions from all users
        db.collectionGroup("Subscriptions")
                .whereEqualTo("active", true)
                .addSnapshotListener((value, error) -> {
                    loader.setVisibility(View.GONE);
                    if (value != null) {
                        subscriptionsList.clear();
                        for (var doc : value.getDocuments()) {
                            SubscriptionModel sub = doc.toObject(SubscriptionModel.class);
                            if (sub != null) {
                                subscriptionsList.add(sub);
                            }
                        }
                        adapter.notifyDataSetChanged();
                        tvEmpty.setVisibility(subscriptionsList.isEmpty() ? View.VISIBLE : View.GONE);
                    }
                });
    }
}
