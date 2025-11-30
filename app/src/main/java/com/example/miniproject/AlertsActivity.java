package com.example.miniproject;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;

public class AlertsActivity extends AppCompatActivity {

    private AlertsViewModel viewModel;
    private RecyclerView rvAlerts;
    private AlertsAdapter alertsAdapter;
    private ProgressBar progressBarAlerts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ThemeManager.applyTheme(this);
        setContentView(R.layout.activity_alerts);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_alerts);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        rvAlerts = findViewById(R.id.rv_alerts);
        progressBarAlerts = findViewById(R.id.progress_bar_alerts); 
        TextView tvEmptyAlerts = findViewById(R.id.tv_empty_alerts);

        viewModel = new ViewModelProvider(this).get(AlertsViewModel.class);

        setupRecyclerView();
        observeViewModel(tvEmptyAlerts);

        viewModel.fetchAlerts();
    }
...
    private void observeViewModel(TextView tvEmptyAlerts) {
        viewModel.alerts.observe(this, resource -> {
            if (resource == null) return;
            switch (resource.status) {
                case LOADING:
                    progressBarAlerts.setVisibility(View.VISIBLE);
                    rvAlerts.setVisibility(View.GONE);
                    tvEmptyAlerts.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    progressBarAlerts.setVisibility(View.GONE);
                    if (resource.data != null && !resource.data.isEmpty()) {
                        rvAlerts.setVisibility(View.VISIBLE);
                        tvEmptyAlerts.setVisibility(View.GONE);
                        alertsAdapter.updateData(resource.data);
                    } else {
                        rvAlerts.setVisibility(View.GONE);
                        tvEmptyAlerts.setVisibility(View.VISIBLE);
                    }
                    break;
                case ERROR:
                    progressBarAlerts.setVisibility(View.GONE);
                    rvAlerts.setVisibility(View.GONE);
                    tvEmptyAlerts.setVisibility(View.VISIBLE);
                    tvEmptyAlerts.setText(resource.message);
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }
}
