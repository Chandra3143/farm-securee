package com.example.miniproject;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.example.miniproject.Land;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class EmployeeManagementViewModel extends ViewModel {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth mAuth = FirebaseAuth.getInstance();

    private final MutableLiveData<Resource<List<Land>>> _lands = new MutableLiveData<>();
    public LiveData<Resource<List<Land>>> lands = _lands;

    private final MutableLiveData<Resource<List<Employee>>> _employees = new MutableLiveData<>();
    public LiveData<Resource<List<Employee>>> employees = _employees;

    private final MutableLiveData<Resource<String>> _addEmployeeStatus = new MutableLiveData<>();
    public LiveData<Resource<String>> addEmployeeStatus = _addEmployeeStatus;

    private final MutableLiveData<Resource<Integer>> _attendanceCount = new MutableLiveData<>();
    public LiveData<Resource<Integer>> attendanceCount = _attendanceCount;

    public void fetchLands() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            _lands.postValue(Resource.error("You must be logged in to see lands.", null));
            return;
        }

        _lands.postValue(Resource.loading(null));
        db.collection("Lands")
                .whereEqualTo("userId", currentUser.getUid())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Land> landList = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Land land = document.toObject(Land.class);
                        land.documentId = document.getId();
                        landList.add(land);
                    }
                    _lands.postValue(Resource.success(landList));
                })
                .addOnFailureListener(e -> {
                    _lands.postValue(Resource.error(e.getMessage(), null));
                });
    }

    public void fetchEmployeesForLand(String landId) {
        if (landId == null) {
            _employees.postValue(Resource.success(new ArrayList<>()));
            return;
        }

        _employees.postValue(Resource.loading(null));
        db.collection("Employees")
                .whereEqualTo("landId", landId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Employee> employeeList = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Employee employee = document.toObject(Employee.class);
                        employee.documentId = document.getId();
                        employeeList.add(employee);
                    }
                    _employees.postValue(Resource.success(employeeList));
                })
                .addOnFailureListener(e -> {
                    _employees.postValue(Resource.error(e.getMessage(), null));
                });
    }

    public void addEmployee(String name, String phno, String age, Land selectedLand) {
        if (selectedLand == null) {
            _addEmployeeStatus.postValue(Resource.error("No land selected.", null));
            return;
        }

        _addEmployeeStatus.postValue(Resource.loading(null));
        db.collection("Employees")
                .whereEqualTo("landId", selectedLand.documentId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        int serialNumber = task.getResult().size() + 1;
                        String employeeId = selectedLand.documentId + "-" + serialNumber;
                        String password = phno + name;

                        mAuth.createUserWithEmailAndPassword(employeeId + "@example.com", password)
                                .addOnCompleteListener(authTask -> {
                                    if (authTask.isSuccessful()) {
                                        Map<String, Object> employee = new HashMap<>();
                                        employee.put("name", name);
                                        employee.put("phno", phno);
                                        employee.put("age", age);
                                        employee.put("employeeId", employeeId);
                                        employee.put("landId", selectedLand.documentId);
                                        employee.put("userId", authTask.getResult().getUser().getUid());

                                        db.collection("Employees")
                                                .add(employee)
                                                .addOnSuccessListener(documentReference -> {
                                                    _addEmployeeStatus.postValue(Resource.success("Employee added successfully! ID: " + employeeId));
                                                })
                                                .addOnFailureListener(e -> _addEmployeeStatus.postValue(Resource.error("Error adding employee to Firestore: " + e.getMessage(), null)));
                                    } else {
                                        _addEmployeeStatus.postValue(Resource.error("Error creating employee account: " + authTask.getException().getMessage(), null));
                                    }
                                });
                    } else {
                        _addEmployeeStatus.postValue(Resource.error("Error getting employee count: " + task.getException().getMessage(), null));
                    }
                });
    }

    public void fetchAttendanceData(String employeeId, int year, int month) {
        String monthString = String.format(Locale.US, "%02d", month);
        String startDate = year + "-" + monthString + "-01";

        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(year, month - 1, 1);
        int lastDay = calendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
        String endDate = year + "-" + monthString + "-" + lastDay;

        _attendanceCount.postValue(Resource.loading(null));
        db.collection("Attendance")
                .whereEqualTo("employeeId", employeeId)
                .whereGreaterThanOrEqualTo("date", startDate)
                .whereLessThanOrEqualTo("date", endDate)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    _attendanceCount.postValue(Resource.success(queryDocumentSnapshots.size()));
                })
                .addOnFailureListener(e -> {
                    _attendanceCount.postValue(Resource.error("Error loading attendance: " + e.getMessage(), null));
                });
    }
}
