package com.example.miniproject;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class CowViewModel extends ViewModel {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth mAuth = FirebaseAuth.getInstance();

    private final MutableLiveData<Resource<List<Cow>>> _cows = new MutableLiveData<>();
    public LiveData<Resource<List<Cow>>> cows = _cows;

    private final MutableLiveData<Alert> _cowAlert = new MutableLiveData<>();
    public LiveData<Alert> cowAlert = _cowAlert;

    public void fetchCows() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            _cows.postValue(Resource.error("You must be logged in to see cows.", null));
            return;
        }

        _cows.postValue(Resource.loading(null));
        db.collection("Users").document(currentUser.getUid()).collection("Cows")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Cow> cowList = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Cow cow = document.toObject(Cow.class);
                        cow.documentId = document.getId();

                        // Calculate expected dates
                        cow.calculateExpectedDueDate();
                        cow.calculateExpectedEndOfLactationDate();

                        // Check for alerts
                        checkForCowAlerts(cow);

                        cowList.add(cow);
                    }
                    _cows.postValue(Resource.success(cowList));
                })
                .addOnFailureListener(e -> {
                    _cows.postValue(Resource.error(e.getMessage(), null));
                });
    }

    private void checkForCowAlerts(Cow cow) {
        // Breeding Alert
        if (cow.isReadyForBreeding()) {
            Alert alert = new Alert(
                    cow.name + " is ready for breeding!",
                    Alert.AlertType.BREEDING_COW,
                    cow.documentId,
                    cow.name
            );
            _cowAlert.postValue(alert);
            saveAlertToFirestore(alert);
        }

        // Calving Alert (within 7 days)
        if (cow.isPregnant && cow.expectedDueDate != null) {
            long diff = cow.expectedDueDate.getTime() - new Date().getTime();
            long days = TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
            if (days <= 7 && days >= 0) {
                Alert alert = new Alert(
                        cow.name + " is due to calve in " + days + " days!",
                        Alert.AlertType.CALVING_COW,
                        cow.documentId,
                        cow.name
                );
                _cowAlert.postValue(alert);
                saveAlertToFirestore(alert);
            }
        }

        // Milking Alert (Lactation ending within 7 days - time to dry off)
        if (cow.expectedEndOfLactationDate != null && cow.lastCalvingDate != null) {
            long diff = cow.expectedEndOfLactationDate.getTime() - new Date().getTime();
            long days = TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
            if (days <= 7 && days >= 0) {
                Alert alert = new Alert(
                        cow.name + "'s lactation period is ending in " + days + " days. Consider drying off.",
                        Alert.AlertType.MILKING_COW,
                        cow.documentId,
                        cow.name
                );
                _cowAlert.postValue(alert);
                saveAlertToFirestore(alert);
            }
        }
    }

    private void saveAlertToFirestore(Alert alert) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            return;
        }
        db.collection("Users").document(currentUser.getUid()).collection("Alerts").add(alert);
    }

    public void recordBirth(Cow mother, String calfName, String calfGender, Date birthDate) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            _cows.postValue(Resource.error("You must be logged in to record a birth.", null));
            return;
        }

        // 1. Create the new calf
        Cow calf = new Cow(calfName, calfGender, birthDate);

        // 2. Add the new calf to the Cows collection
        db.collection("Users").document(currentUser.getUid()).collection("Cows")
                .add(calf)
                .addOnSuccessListener(documentReference -> {
                    // 3. Update the mother cow
                    db.collection("Users").document(currentUser.getUid()).collection("Cows")
                            .document(mother.documentId)
                            .update(
                                    "isPregnant", false,
                                    "lastCalvingDate", birthDate
                            )
                            .addOnSuccessListener(aVoid -> {
                                Alert alert = new Alert("Birth recorded successfully for " + mother.name, Alert.AlertType.INFO, null, null);
                                _cowAlert.postValue(alert);
                                saveAlertToFirestore(alert);
                                // 4. Refresh the list of cows
                                fetchCows();
                            })
                            .addOnFailureListener(e -> {
                                _cowAlert.postValue(new Alert("Failed to update mother cow: " + e.getMessage(), Alert.AlertType.ERROR, null, null));
                            });
                })
                .addOnFailureListener(e -> {
                    _cowAlert.postValue(new Alert("Failed to add new calf: " + e.getMessage(), Alert.AlertType.ERROR, null, null));
                });
    }
}
