package com.example.miniproject;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class BreedingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ThemeManager.applyTheme(this);
        setContentView(R.layout.activity_breeding);

        ViewPager2 viewPager = findViewById(R.id.view_pager_breeding);
        TabLayout tabLayout = findViewById(R.id.tabs_breeding);

        BreedingPagerAdapter adapter = new BreedingPagerAdapter(this);
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0:
                            tab.setText("Cows");
                            break;
                        case 1:
                            tab.setText("Hens");
                            break;
                    }
                }).attach();
    }
}
