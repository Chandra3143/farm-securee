package com.example.miniproject;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class BreedingPagerAdapter extends FragmentStateAdapter {

    public BreedingPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new CowFragment();
            case 1:
                return new HenFragment();
            default:
                return new CowFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}
