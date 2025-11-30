package com.example.miniproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.example.miniproject.Land;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class EmployeeManagementActivity extends AppCompatActivity implements EmployeeAdapter.OnAttendanceButtonClickListener, EmployeeAdapter.OnTrackLocationButtonClickListener {

    private DrawerLayout drawerLayout;
    private Spinner spinnerLandSelect;
    private RecyclerView rvEmployeeList;
    private ProgressBar progressBarLands;
    private ProgressBar progressBarEmployees;

    private EmployeeManagementViewModel viewModel;
    private EmployeeAdapter employeeAdapter;
    private LandSpinnerAdapter landSpinnerAdapter;
    private List<Land> landList = new ArrayList<>();
    private Land selectedLand;
    private FirebaseAuth mAuth;

    private TextView tvAttendanceCount;
    private ProgressBar progressBarAttendance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_management);

        viewModel = new ViewModelProvider(this).get(EmployeeManagementViewModel.class);
        mAuth = FirebaseAuth.getInstance();

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupSpinner();
        setupNavigationView();
        observeViewModel();

        viewModel.fetchLands();

        findViewById(R.id.fab_add_employee).setOnClickListener(v -> showAddEmployeeDialog());
    }

    private void initViews() {
        drawerLayout = findViewById(R.id.drawer_layout_employee);
        spinnerLandSelect = findViewById(R.id.spinner_land_select);
        rvEmployeeList = findViewById(R.id.rv_employee_list);
        progressBarLands = findViewById(R.id.progress_bar_lands);
        progressBarEmployees = findViewById(R.id.progress_bar_employees);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar_employee);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
    }

    private void setupNavigationView() {
        NavigationView navigationView = findViewById(R.id.nav_view_employee);
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                startActivity(new Intent(EmployeeManagementActivity.this, OwnerDashboardActivity.class));
            } else if (id == R.id.nav_land) {
                startActivity(new Intent(EmployeeManagementActivity.this, LandActivity.class));
            } else if (id == R.id.nav_animals) {
                startActivity(new Intent(EmployeeManagementActivity.this, AnimalsActivity.class));
            } else if (id == R.id.nav_breeding) {
                startActivity(new Intent(EmployeeManagementActivity.this, BreedingActivity.class));
            } else if (id == R.id.nav_meat_animals) {
                startActivity(new Intent(EmployeeManagementActivity.this, MeatActivity.class));
            } else if (id == R.id.nav_logout) {
                mAuth.signOut();
                startActivity(new Intent(EmployeeManagementActivity.this, LoginSelectionActivity.class));
                finishAffinity();
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    private void setupRecyclerView() {
        employeeAdapter = new EmployeeAdapter(new ArrayList<>(), this, this);
        rvEmployeeList.setLayoutManager(new LinearLayoutManager(this));
        rvEmployeeList.setAdapter(employeeAdapter);
    }

    private void setupSpinner() {
        landSpinnerAdapter = new LandSpinnerAdapter(this, R.layout.item_land_spinner, landList);
        spinnerLandSelect.setAdapter(landSpinnerAdapter);
        spinnerLandSelect.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedLand = landList.get(position);
                viewModel.fetchEmployeesForLand(selectedLand.documentId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedLand = null;
                employeeAdapter.updateData(new ArrayList<>());
            }
        });
    }

    private void observeViewModel() {
        viewModel.lands.observe(this, resource -> {
            switch (resource.status) {
                case LOADING:
                    progressBarLands.setVisibility(View.VISIBLE);
                    spinnerLandSelect.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    progressBarLands.setVisibility(View.GONE);
                    spinnerLandSelect.setVisibility(View.VISIBLE);
                    landList.clear();
                    landList.addAll(resource.data);
                    landSpinnerAdapter.notifyDataSetChanged();
                    if (!landList.isEmpty()) {
                        spinnerLandSelect.setSelection(0);
                    }
                    break;
                case ERROR:
                    progressBarLands.setVisibility(View.GONE);
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });

        viewModel.employees.observe(this, resource -> {
            switch (resource.status) {
                case LOADING:
                    progressBarEmployees.setVisibility(View.VISIBLE);
                    rvEmployeeList.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    progressBarEmployees.setVisibility(View.GONE);
                    rvEmployeeList.setVisibility(View.VISIBLE);
                    employeeAdapter.updateData(resource.data);
                    break;
                case ERROR:
                    progressBarEmployees.setVisibility(View.GONE);
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });

        viewModel.addEmployeeStatus.observe(this, resource -> {
            switch (resource.status) {
                case LOADING:
                    // Show a loading dialog or progress bar
                    break;
                case SUCCESS:
                    Toast.makeText(this, resource.data, Toast.LENGTH_LONG).show();
                    viewModel.fetchEmployeesForLand(selectedLand.documentId); // Refresh employee list
                    break;
                case ERROR:
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });

        viewModel.attendanceCount.observe(this, resource -> {
            // Assuming you have a dialog open to show this
            // You'll need to manage the dialog instance to update the TextView
            if (tvAttendanceCount != null) {
                switch (resource.status) {
                    case LOADING:
                        progressBarAttendance.setVisibility(View.VISIBLE);
                        tvAttendanceCount.setVisibility(View.GONE);
                        break;
                    case SUCCESS:
                        progressBarAttendance.setVisibility(View.GONE);
                        tvAttendanceCount.setVisibility(View.VISIBLE);
                        tvAttendanceCount.setText("Attendance: " + resource.data);
                        break;
                    case ERROR:
                        progressBarAttendance.setVisibility(View.GONE);
                        tvAttendanceCount.setVisibility(View.VISIBLE);
                        Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                        break;
                }
            }
        });
    }

    private void showAddEmployeeDialog() {
        if (selectedLand == null) {
            Toast.makeText(this, "Please select a land first.", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_employee, null);
        builder.setView(dialogView);

        final EditText etEmployeeName = dialogView.findViewById(R.id.et_employee_name);
        final EditText etEmployeePhno = dialogView.findViewById(R.id.et_employee_phno);
        final EditText etEmployeeAge = dialogView.findViewById(R.id.et_employee_age);

        builder.setTitle("Add Employee");
        builder.setPositiveButton("Save", (dialog, which) -> {
            String name = etEmployeeName.getText().toString().trim();
            String phno = etEmployeePhno.getText().toString().trim();
            String age = etEmployeeAge.getText().toString().trim();

            if (name.isEmpty() || phno.isEmpty() || age.isEmpty()) {
                Toast.makeText(EmployeeManagementActivity.this, "Please enter all details.", Toast.LENGTH_SHORT).show();
                return;
            }
            viewModel.addEmployee(name, phno, age, selectedLand);
        });
        builder.setNegativeButton("Cancel", null);

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_refresh, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_refresh) {
            if (selectedLand != null) {
                viewModel.fetchEmployeesForLand(selectedLand.documentId);
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onAttendanceButtonClick(Employee employee) {
        showAttendanceDialog(employee);
    }

    @Override
    public void onTrackLocationButtonClick(Employee employee) {
        Intent intent = new Intent(this, TrackEmployeeActivity.class);
        intent.putExtra("employeeId", employee.employeeId);
        startActivity(intent);
    }

    private void showAttendanceDialog(Employee employee) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_view_attendance, null);
        builder.setView(dialogView);

        Spinner spinnerMonth = dialogView.findViewById(R.id.spinner_month);
        Spinner spinnerYear = dialogView.findViewById(R.id.spinner_year);
        tvAttendanceCount = dialogView.findViewById(R.id.tv_attendance_count);
        progressBarAttendance = dialogView.findViewById(R.id.progress_bar_attendance);

        ArrayAdapter<CharSequence> monthAdapter = ArrayAdapter.createFromResource(this,
                R.array.months_array, android.R.layout.simple_spinner_item);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        ArrayList<String> years = new ArrayList<>();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int i = currentYear; i >= currentYear - 5; i--) {
            years.add(Integer.toString(i));
        }
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, years);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerYear.setAdapter(yearAdapter);

        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int year = Integer.parseInt(spinnerYear.getSelectedItem().toString());
                int month = spinnerMonth.getSelectedItemPosition() + 1;
                viewModel.fetchAttendanceData(employee.employeeId, year, month);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };

        spinnerMonth.setOnItemSelectedListener(listener);
        spinnerYear.setOnItemSelectedListener(listener);

        builder.setTitle("View Attendance");
        builder.setPositiveButton("Close", null);

        AlertDialog dialog = builder.create();
        dialog.show();
    }
}