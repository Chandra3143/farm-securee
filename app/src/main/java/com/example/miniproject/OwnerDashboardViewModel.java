package com.example.miniproject;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.github.mikephil.charting.data.BarEntry;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class OwnerDashboardViewModel extends ViewModel {

    private final FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private final MutableLiveData<Resource<String>> _userName = new MutableLiveData<>();
    public LiveData<Resource<String>> userName = _userName;

    private final MutableLiveData<String> _userEmail = new MutableLiveData<>();
    public LiveData<String> userEmail = _userEmail;

    private final MutableLiveData<Resource<Integer>> _activeStaffCount = new MutableLiveData<>();
    public LiveData<Resource<Integer>> activeStaffCount = _activeStaffCount;

    private final MutableLiveData<Resource<List<Animal>>> _animals = new MutableLiveData<>();
    public LiveData<Resource<List<Animal>>> animals = _animals;

    private final MutableLiveData<Resource<List<BarEntry>>> _chartData = new MutableLiveData<>();
    public LiveData<Resource<List<BarEntry>>> chartData = _chartData;

    private final MutableLiveData<List<String>> _landNames = new MutableLiveData<>();
    public LiveData<List<String>> landNames = _landNames;

    private final MutableLiveData<Integer> _unreadAlertsCount = new MutableLiveData<>();
    public LiveData<Integer> unreadAlertsCount = _unreadAlertsCount;


    public void loadUserData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String email = currentUser.getEmail();
            _userEmail.setValue(email);
            _userName.postValue(Resource.loading(null));
            db.collection("Owners").whereEqualTo("email", email)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                                _userName.postValue(Resource.success(document.getString("name")));
                            }
                        } else {
                            _userName.postValue(Resource.error("User not found", null));
                        }
                    })
                    .addOnFailureListener(e -> {
                        _userName.postValue(Resource.error(e.getMessage(), null));
                    });
            fetchUnreadAlertsCount();
        }
    }

    public void fetchUnreadAlertsCount() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            db.collection("Users").document(currentUser.getUid()).collection("Alerts")
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        _unreadAlertsCount.postValue(queryDocumentSnapshots.size());
                    })
                    .addOnFailureListener(e -> {
                        // Handle the error, e.g., post 0 or an error state
                        _unreadAlertsCount.postValue(0);
                    });
        }
    }


    public void fetchAnimals() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            _animals.postValue(Resource.loading(null));
            db.collection("Users").document(currentUser.getUid()).collection("Animals")
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        List<Animal> animalList = new ArrayList<>();
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            Animal animal = document.toObject(Animal.class);
                            animal.documentId = document.getId();
                            animalList.add(animal);
                        }
                        _animals.postValue(Resource.success(animalList));
                    })
                    .addOnFailureListener(e -> {
                        _animals.postValue(Resource.error(e.getMessage(), null));
                    });
        }
    }

    public void fetchLandsAndEmployees() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            _activeStaffCount.postValue(Resource.loading(null));
            _chartData.postValue(Resource.loading(null));
            db.collection("Lands").whereEqualTo("userId", currentUser.getUid())
                    .get()
                    .addOnSuccessListener(landDocuments -> {
                        ArrayList<BarEntry> entries = new ArrayList<>();
                        ArrayList<String> landNameList = new ArrayList<>();
                        final int[] totalStaff = {0};
                        final int[] landIndex = {0};

                        if (landDocuments.isEmpty()) {
                            _activeStaffCount.postValue(Resource.success(0));
                            _chartData.postValue(Resource.success(new ArrayList<>()));
                            _landNames.postValue(new ArrayList<>());
                            return;
                        }

                        for (QueryDocumentSnapshot landDocument : landDocuments) {
                            landNameList.add(landDocument.getString("name"));
                            db.collection("Employees").whereEqualTo("landId", landDocument.getId())
                                    .get()
                                    .addOnSuccessListener(employeeDocuments -> {
                                        int staffCount = employeeDocuments.size();
                                        entries.add(new BarEntry(landIndex[0], staffCount));
                                        totalStaff[0] += staffCount;
                                        _activeStaffCount.postValue(Resource.success(totalStaff[0]));

                                        if (entries.size() == landNameList.size()) {
                                            _chartData.postValue(Resource.success(entries));
                                            _landNames.postValue(landNameList);
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        _activeStaffCount.postValue(Resource.error(e.getMessage(), null));
                                        _chartData.postValue(Resource.error(e.getMessage(), null));
                                    });
                            landIndex[0]++;
                        }
                    })
                    .addOnFailureListener(e -> {
                        _activeStaffCount.postValue(Resource.error(e.getMessage(), null));
                        _chartData.postValue(Resource.error(e.getMessage(), null));
                    });
        }
    }
}
