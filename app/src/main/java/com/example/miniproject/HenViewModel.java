package com.example.miniproject;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class HenViewModel extends ViewModel {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth mAuth = FirebaseAuth.getInstance();

    private final MutableLiveData<Resource<List<Hen>>> _hens = new MutableLiveData<>();
    public LiveData<Resource<List<Hen>>> hens = _hens;

    private final MutableLiveData<Alert> _henAlert = new MutableLiveData<>();
    public LiveData<Alert> henAlert = _henAlert;

    public void fetchHens() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            _hens.postValue(Resource.error("You must be logged in to see hens.", null));
            return;
        }

        _hens.postValue(Resource.loading(null));
        db.collection("Users").document(currentUser.getUid()).collection("Hens")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Hen> henList = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Hen hen = document.toObject(Hen.class);
                        hen.documentId = document.getId();

                        // Calculate expected dates and maturity
                        hen.calculateStartOfLayingDate();
                        hen.calculateExpectedHatchDate();

                        // Check for alerts
                        checkForHenAlerts(hen);

                        henList.add(hen);
                    }
                    _hens.postValue(Resource.success(henList));
                })
                .addOnFailureListener(e -> {
                    _hens.postValue(Resource.error(e.getMessage(), null));
                });
    }

    private void checkForHenAlerts(Hen hen) {
        // Laying Alert
        if (hen.isReadyToLayEggs()) {
            _henAlert.postValue(new Alert(
                    hen.name + " is ready to lay eggs!",
                    Alert.AlertType.LAYING_HEN,
                    hen.documentId,
                    hen.name
            ));
        }

        // Hatching Alert (within 3 days)
        if (hen.isHatching && hen.expectedHatchDate != null) {
            long diff = hen.expectedHatchDate.getTime() - new Date().getTime();
            long days = TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
            if (days <= 3 && days >= 0) {
                _henAlert.postValue(new Alert(
                        hen.name + " eggs are due to hatch in " + days + " days!",
                        Alert.AlertType.HATCHING_HEN,
                        hen.documentId,
                        hen.name
                ));
            }
        }
    }
}
