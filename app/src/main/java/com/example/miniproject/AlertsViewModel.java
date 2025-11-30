package com.example.miniproject;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AlertsViewModel extends ViewModel {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth mAuth = FirebaseAuth.getInstance();

    private final MutableLiveData<Resource<List<Alert>>> _alerts = new MutableLiveData<>();
    public LiveData<Resource<List<Alert>>> alerts = _alerts;

    public void fetchAlerts() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            _alerts.postValue(Resource.error("You must be logged in to see alerts.", null));
            return;
        }

        _alerts.postValue(Resource.loading(null));
        db.collection("Users").document(currentUser.getUid()).collection("Alerts")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Alert> alertList = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Alert alert = document.toObject(Alert.class);
                        alertList.add(alert);
                    }
                    _alerts.postValue(Resource.success(alertList));
                })
                .addOnFailureListener(e -> {
                    _alerts.postValue(Resource.error(e.getMessage(), null));
                });
    }
}
