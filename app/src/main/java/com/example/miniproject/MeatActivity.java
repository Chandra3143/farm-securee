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
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class MeatActivity extends AppCompatActivity {

    private MeatViewModel viewModel;
    private RecyclerView rvMeatAnimals;
    private MeatAnimalAdapter meatAnimalAdapter;
    private ProgressBar progressBarMeatAnimals;
    private FloatingActionButton fabAddMeatAnimal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ThemeManager.applyTheme(this);
        setContentView(R.layout.activity_meat);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_meat);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        rvMeatAnimals = findViewById(R.id.rv_meat_animals);
        progressBarMeatAnimals = findViewById(R.id.progress_bar_meat_animals);
        fabAddMeatAnimal = findViewById(R.id.fab_add_meat_animal);

        viewModel = new ViewModelProvider(this).get(MeatViewModel.class);

        setupRecyclerView();
        observeViewModel();

        viewModel.fetchMeatAnimals();

        fabAddMeatAnimal.setOnClickListener(v -> {
            // TODO: Implement dialog to add new meat animal
            Toast.makeText(this, "Add new meat animal", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void setupRecyclerView() {
        meatAnimalAdapter = new MeatAnimalAdapter(new ArrayList<>());
        rvMeatAnimals.setLayoutManager(new LinearLayoutManager(this));
        rvMeatAnimals.setAdapter(meatAnimalAdapter);
    }

    private void observeViewModel() {
        viewModel.meatAnimals.observe(this, resource -> {
            switch (resource.status) {
                case LOADING:
                    progressBarMeatAnimals.setVisibility(View.VISIBLE);
                    rvMeatAnimals.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    progressBarMeatAnimals.setVisibility(View.GONE);
                    rvMeatAnimals.setVisibility(View.VISIBLE);
                    meatAnimalAdapter.updateData(resource.data);
                    break;
                case ERROR:
                    progressBarMeatAnimals.setVisibility(View.GONE);
                    rvMeatAnimals.setVisibility(View.VISIBLE);
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });

        viewModel.meatAnimalAlert.observe(this, alert -> {
            if (alert != null) {
                Toast.makeText(this, alert.message, Toast.LENGTH_LONG).show();
                // Optionally, you could handle different alert types visually here
            }
        });
    }
}
