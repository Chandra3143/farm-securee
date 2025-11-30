package com.example.miniproject;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;

public class HenFragment extends Fragment {

    private HenViewModel viewModel;
    private RecyclerView rvHens;
    private HenAdapter henAdapter;
    private ProgressBar progressBarHens;

    public HenFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_hen, container, false);

        rvHens = view.findViewById(R.id.rv_hens);
        progressBarHens = view.findViewById(R.id.progress_bar_hens);

        viewModel = new ViewModelProvider(this).get(HenViewModel.class);

        setupRecyclerView();
        observeViewModel();

        viewModel.fetchHens();

        return view;
    }

    private void setupRecyclerView() {
        henAdapter = new HenAdapter(new ArrayList<>());
        rvHens.setLayoutManager(new LinearLayoutManager(getContext()));
        rvHens.setAdapter(henAdapter);
    }

    private void observeViewModel() {
        viewModel.hens.observe(getViewLifecycleOwner(), resource -> {
            switch (resource.status) {
                case LOADING:
                    progressBarHens.setVisibility(View.VISIBLE);
                    rvHens.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    progressBarHens.setVisibility(View.GONE);
                    rvHens.setVisibility(View.VISIBLE);
                    henAdapter.updateData(resource.data);
                    break;
                case ERROR:
                    progressBarHens.setVisibility(View.GONE);
                    rvHens.setVisibility(View.VISIBLE);
                    Toast.makeText(getContext(), resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });

        viewModel.henAlert.observe(getViewLifecycleOwner(), alert -> {
            if (alert != null) {
                Toast.makeText(getContext(), alert.message, Toast.LENGTH_LONG).show();
                // Optionally, you could handle different alert types visually here
            }
        });
    }
}
