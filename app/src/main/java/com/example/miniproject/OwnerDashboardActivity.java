package com.example.miniproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.navigation.NavigationView;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

public class OwnerDashboardActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private MaterialToolbar toolbar;
    private TextView tvActiveStaffCount;
    private TextView navHeaderUserName;
    private TextView navHeaderUserEmail;
    private MaterialCardView cardCriticalAlerts;
    private RecyclerView rvAnimalsDashboard;
    private AnimalAdapter animalAdapter;
    private BarChart chart;
    private ProgressBar progressBarChart;
    private ProgressBar progressBarStaff;
    private ProgressBar progressBarAnimals;
    private TextView tv_critical_alerts_count;
    private TextView tv_empty_animals;
    private OwnerDashboardViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ThemeManager.applyTheme(this);
        setContentView(R.layout.activity_owner_dashboard);

        viewModel = new ViewModelProvider(this).get(OwnerDashboardViewModel.class);

        initViews();
        setupNavigation();
        setupListeners();
        setupRecyclerView();
        observeViewModel();

        viewModel.loadUserData();
        viewModel.fetchAnimals();
        viewModel.fetchLandsAndEmployees();

        // Enqueue the breeding alert worker
        PeriodicWorkRequest breedingAlertWorkRequest =
                new PeriodicWorkRequest.Builder(BreedingAlertWorker.class, 12, TimeUnit.HOURS)
                        .build();
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "breedingAlertWork",
                ExistingPeriodicWorkPolicy.KEEP,
                breedingAlertWorkRequest
        );
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void initViews() {
        drawerLayout = findViewById(R.id.drawer_layout);
        toolbar = findViewById(R.id.toolbar);
        tvActiveStaffCount = findViewById(R.id.tv_active_staff_count);
        cardCriticalAlerts = findViewById(R.id.card_critical_alerts);
        rvAnimalsDashboard = findViewById(R.id.rv_animals_dashboard);
        chart = findViewById(R.id.chart_container);
        progressBarChart = findViewById(R.id.progress_bar_chart);
        progressBarStaff = findViewById(R.id.progress_bar_staff);
        progressBarAnimals = findViewById(R.id.progress_bar_animals);
        tv_critical_alerts_count = findViewById(R.id.tv_critical_alerts_count);
        tv_empty_animals = findViewById(R.id.tv_empty_animals);

        setSupportActionBar(toolbar);
    }

    private void setupNavigation() {
        NavigationView navigationView = findViewById(R.id.nav_view);
        View headerView = navigationView.getHeaderView(0);
        navHeaderUserName = headerView.findViewById(R.id.nav_header_user_name);
        navHeaderUserEmail = headerView.findViewById(R.id.nav_header_user_email);

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_employees) {
                startActivity(new Intent(OwnerDashboardActivity.this, EmployeeManagementActivity.class));
            } else if (id == R.id.nav_alerts) {
                startActivity(new Intent(OwnerDashboardActivity.this, AlertsActivity.class));
            } else if (id == R.id.nav_land) {
                startActivity(new Intent(OwnerDashboardActivity.this, LandActivity.class));
            } else if (id == R.id.nav_animals) {
                startActivity(new Intent(OwnerDashboardActivity.this, AnimalsActivity.class));
            } else if (id == R.id.nav_breeding) {
                startActivity(new Intent(OwnerDashboardActivity.this, BreedingActivity.class));
            } else if (id == R.id.nav_meat_animals) {
                startActivity(new Intent(OwnerDashboardActivity.this, MeatActivity.class));
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(OwnerDashboardActivity.this, SettingsActivity.class));
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    private void setupListeners() {
        toolbar.setNavigationOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        cardCriticalAlerts.setOnClickListener(v -> {
            Intent intent = new Intent(OwnerDashboardActivity.this, AlertsActivity.class);
            startActivity(intent);
        });
    }

    private void setupRecyclerView() {
        rvAnimalsDashboard.setLayoutManager(new LinearLayoutManager(this));
        animalAdapter = new AnimalAdapter(new ArrayList<>());
        rvAnimalsDashboard.setAdapter(animalAdapter);
    }

    private void observeViewModel() {
        viewModel.userName.observe(this, resource -> {
            switch (resource.status) {
                case LOADING:
                    // You might want to show a progress bar in the nav header
                    break;
                case SUCCESS:
                    navHeaderUserName.setText(resource.data);
                    break;
                case ERROR:
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });

        viewModel.userEmail.observe(this, email -> navHeaderUserEmail.setText(email));

        viewModel.activeStaffCount.observe(this, resource -> {
            switch (resource.status) {
                case LOADING:
                    progressBarStaff.setVisibility(View.VISIBLE);
                    tvActiveStaffCount.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    progressBarStaff.setVisibility(View.GONE);
                    tvActiveStaffCount.setVisibility(View.VISIBLE);
                    tvActiveStaffCount.setText(String.valueOf(resource.data));
                    break;
                case ERROR:
                    progressBarStaff.setVisibility(View.GONE);
                    tvActiveStaffCount.setVisibility(View.VISIBLE);
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });

        viewModel.animals.observe(this, resource -> {
            switch (resource.status) {
                case LOADING:
                    progressBarAnimals.setVisibility(View.VISIBLE);
                    rvAnimalsDashboard.setVisibility(View.GONE);
                    tv_empty_animals.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    progressBarAnimals.setVisibility(View.GONE);
                    if (resource.data != null && !resource.data.isEmpty()) {
                        rvAnimalsDashboard.setVisibility(View.VISIBLE);
                        tv_empty_animals.setVisibility(View.GONE);
                        animalAdapter.updateData(resource.data);
                    } else {
                        rvAnimalsDashboard.setVisibility(View.GONE);
                        tv_empty_animals.setVisibility(View.VISIBLE);
                    }
                    break;
                case ERROR:
                    progressBarAnimals.setVisibility(View.GONE);
                    rvAnimalsDashboard.setVisibility(View.GONE);
                    tv_empty_animals.setVisibility(View.VISIBLE);
                    tv_empty_animals.setText(resource.message);
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });

        viewModel.chartData.observe(this, resource -> {
            switch (resource.status) {
                case LOADING:
                    progressBarChart.setVisibility(View.VISIBLE);
                    chart.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    if (viewModel.landNames.getValue() != null) {
                        setupChart(resource.data, viewModel.landNames.getValue());
                    }
                    break;
                case ERROR:
                    progressBarChart.setVisibility(View.GONE);
                    chart.setVisibility(View.VISIBLE);
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });

        viewModel.landNames.observe(this, landNames -> {
            if (viewModel.chartData.getValue() != null && viewModel.chartData.getValue().status == Resource.Status.SUCCESS) {
                setupChart(viewModel.chartData.getValue().data, landNames);
            }
        });

        viewModel.unreadAlertsCount.observe(this, count -> {
            NavigationView navigationView = findViewById(R.id.nav_view);
            View unreadDot = navigationView.getMenu().findItem(R.id.nav_alerts).getActionView().findViewById(R.id.iv_unread_dot);
            if (unreadDot != null) {
                unreadDot.setVisibility(count > 0 ? View.VISIBLE : View.GONE);
            }
            tv_critical_alerts_count.setText(String.valueOf(count));
        });
    }

    private void setupChart(List<BarEntry> entries, List<String> landNames) {
        progressBarChart.setVisibility(View.GONE);
        chart.setVisibility(View.VISIBLE);
        BarDataSet dataSet = new BarDataSet(entries, "Attendance");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);

        BarData data = new BarData(dataSet);
        chart.setData(data);
        chart.getXAxis().setValueFormatter(new com.github.mikephil.charting.formatter.IndexAxisValueFormatter(landNames));
        chart.getDescription().setEnabled(false);
        chart.invalidate();
    }
}