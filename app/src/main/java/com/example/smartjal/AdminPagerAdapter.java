package com.example.smartjal;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class AdminPagerAdapter extends FragmentStateAdapter {

    public AdminPagerAdapter(AppCompatActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new AllOrdersFragment();
            case 1:
                return new AllSubscriptionsFragment();
            case 2:
                return new AdminSummaryFragment();
            default:
                return new AllOrdersFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
