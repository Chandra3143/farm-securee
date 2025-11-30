package com.example.miniproject;

import android.app.AlertDialog;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.Date;

public class CowFragment extends Fragment implements CowAdapter.OnCowActionListener {

    private CowViewModel viewModel;
    private RecyclerView rvCows;
    private CowAdapter cowAdapter;
    private ProgressBar progressBarCows;

    public CowFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cow, container, false);

        rvCows = view.findViewById(R.id.rv_cows);
        progressBarCows = view.findViewById(R.id.progress_bar_cows);
        TextView tvEmptyCows = view.findViewById(R.id.tv_empty_cows);

        viewModel = new ViewModelProvider(this).get(CowViewModel.class);

        setupRecyclerView();
        observeViewModel(tvEmptyCows);

        viewModel.fetchCows();

        return view;
    }
...
    private void observeViewModel(TextView tvEmptyCows) {
        viewModel.cows.observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) return;
            switch (resource.status) {
                case LOADING:
                    progressBarCows.setVisibility(View.VISIBLE);
                    rvCows.setVisibility(View.GONE);
                    tvEmptyCows.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    progressBarCows.setVisibility(View.GONE);
                    if (resource.data != null && !resource.data.isEmpty()) {
                        rvCows.setVisibility(View.VISIBLE);
                        tvEmptyCows.setVisibility(View.GONE);
                        cowAdapter.updateData(resource.data);
                    } else {
                        rvCows.setVisibility(View.GONE);
                        tvEmptyCows.setVisibility(View.VISIBLE);
                    }
                    break;
                case ERROR:
                    progressBarCows.setVisibility(View.GONE);
                    rvCows.setVisibility(View.GONE);
                    tvEmptyCows.setVisibility(View.VISIBLE);
                    tvEmptyCows.setText(resource.message);
                    Toast.makeText(getContext(), resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
...
    }

    @Override
    public void onRecordBirth(Cow mother) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_record_birth, null);
        builder.setView(dialogView);

        final EditText etCalfName = dialogView.findViewById(R.id.et_calf_name);
        final RadioGroup rgCalfGender = dialogView.findViewById(R.id.rg_calf_gender);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String calfName = etCalfName.getText().toString().trim();
            int selectedGenderId = rgCalfGender.getCheckedRadioButtonId();
            if (calfName.isEmpty() || selectedGenderId == -1) {
                Toast.makeText(getContext(), "Please enter all details.", Toast.LENGTH_SHORT).show();
                return;
            }
            RadioButton selectedGender = dialogView.findViewById(selectedGenderId);
            String calfGender = selectedGender.getText().toString();

            viewModel.recordBirth(mother, calfName, calfGender, new Date());
        });
        builder.setNegativeButton("Cancel", null);

        AlertDialog dialog = builder.create();
        dialog.show();
    }
}
