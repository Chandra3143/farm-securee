package com.example.miniproject;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class BreedingAlertWorker extends Worker {

    private static final String TAG = "BreedingAlertWorker";

    public BreedingAlertWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d(TAG, "Breeding alert worker started.");

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Log.d(TAG, "User not logged in, stopping worker.");
            return Result.failure();
        }

        db.collection("Users").document(currentUser.getUid()).collection("Cows")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Cow cow = document.toObject(Cow.class);
                        if (cow.isReadyForBreeding()) {
                            // In a real app, you'd send a push notification here.
                            // For now, we'll just log a message.
                            Log.d(TAG, "Cow " + cow.name + " is ready for breeding! Triggering notification...");
                            // You would also save this to the Alerts collection
                            Alert alert = new Alert(
                                    cow.name + " is ready for breeding!",
                                    Alert.AlertType.BREEDING_COW,
                                    document.getId(),
                                    cow.name
                            );
                            db.collection("Users").document(currentUser.getUid()).collection("Alerts").add(alert);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching cows for breeding alerts.", e);
                });

        return Result.success();
    }
}
