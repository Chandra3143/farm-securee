package com.example.miniproject;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MeatViewModel extends ViewModel {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth mAuth = FirebaseAuth.getInstance();

    private final MutableLiveData<Resource<List<MeatAnimal>>> _meatAnimals = new MutableLiveData<>();
    public LiveData<Resource<List<MeatAnimal>>> meatAnimals = _meatAnimals;

    private final MutableLiveData<Alert> _meatAnimalAlert = new MutableLiveData<>();
    public LiveData<Alert> meatAnimalAlert = _meatAnimalAlert;

    public void fetchMeatAnimals() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            _meatAnimals.postValue(Resource.error("You must be logged in to see meat animals.", null));
            return;
        }

        _meatAnimals.postValue(Resource.loading(null));
        db.collection("Users").document(currentUser.getUid()).collection("MeatAnimals")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<MeatAnimal> meatAnimalList = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        MeatAnimal meatAnimal = document.toObject(MeatAnimal.class);
                        meatAnimal.documentId = document.getId();

                        // Calculate readiness
                        meatAnimal.isReady = meatAnimal.isReadyForMeat();

                        // Check for alerts
                        checkForMeatAnimalAlerts(meatAnimal);

                        meatAnimalList.add(meatAnimal);
                    }
                    _meatAnimals.postValue(Resource.success(meatAnimalList));
                })
                .addOnFailureListener(e -> {
                    _meatAnimals.postValue(Resource.error(e.getMessage(), null));
                });
    }

    private void checkForMeatAnimalAlerts(MeatAnimal meatAnimal) {
        if (meatAnimal.isReadyForMeat()) {
            _meatAnimalAlert.postValue(new Alert(
                    meatAnimal.name + " (" + meatAnimal.type + ") is ready for meat!",
                    Alert.AlertType.MEAT_READY_ANIMAL,
                    meatAnimal.documentId,
                    meatAnimal.name
            ));
        }
    }
}
