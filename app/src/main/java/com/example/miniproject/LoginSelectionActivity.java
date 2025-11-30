package com.example.miniproject;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.common.GooglePlayServicesNotAvailableException;
import com.google.android.gms.common.GooglePlayServicesRepairableException;
import com.google.android.gms.security.ProviderInstaller;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginSelectionActivity extends AppCompatActivity implements ProviderInstaller.ProviderInstallListener {

    private static final String TAG = "LoginSelectionActivity";
    private static final int ERROR_DIALOG_REQUEST_CODE = 1;
    private boolean retryProviderInstall;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_login);

        ProviderInstaller.installIfNeededAsync(this, this);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    @Override
    public void onProviderInstalled() {
        Log.i(TAG, "Security provider installed.");
        // App is ready to go.
    }

    @Override
    public void onProviderInstallFailed(int errorCode, Intent recoveryIntent) {
        GoogleApiAvailability.getInstance().showErrorDialogFragment(
                this,
                errorCode,
                ERROR_DIALOG_REQUEST_CODE,
                new DialogInterface.OnCancelListener() {
                    @Override
                    public void onCancel(DialogInterface dialog) {
                        // The user chose not to install Google Play Services.
                        onProviderInstallerNotAvailable();
                    }
                });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == ERROR_DIALOG_REQUEST_CODE) {
            // We resume the installation of the provider
            retryProviderInstall = true;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (retryProviderInstall) {
            // We need to make sure that ProviderInstaller is up-to-date.
            ProviderInstaller.installIfNeededAsync(this, this);
        }
        retryProviderInstall = false;
    }


    private void onProviderInstallerNotAvailable() {
        // This is reached if the provider cannot be updated for some reason.
        // App should consider all HTTP communication to be insecure.
        // If the app absolutely needs a secure connection, it should not proceed.
        Toast.makeText(this, "Security provider not available. Some features may not work.", Toast.LENGTH_LONG).show();
    }


    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            checkUserRoleAndRedirect(currentUser.getUid());
        }
    }

    private void checkUserRoleAndRedirect(String uid) {
        db.collection("Users").document(uid).get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();
                    if (document.exists()) {
                        String role = document.getString("role");
                        if ("owner".equals(role)) {
                            startActivity(new Intent(LoginSelectionActivity.this, OwnerDashboardActivity.class));
                            finish();
                        } else if ("employee".equals(role)) {
                            startActivity(new Intent(LoginSelectionActivity.this, EmployeeDashboardActivity.class));
                            finish();
                        }
                    } else {
                        // User document doesn't exist, they should log in again.
                    }
                } else {
                    // Failed to get user document
                    Toast.makeText(LoginSelectionActivity.this, "Failed to get user details.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }


    public void onOwnerLoginClick(View view) {
        // Handle Owner Login click
        Intent intent = new Intent(this, OwnerLoginActivity.class);
        startActivity(intent);
    }

    public void onEmployeeLoginClick(View view) {
        // Handle Employee Login click
        Intent intent = new Intent(this, EmployeeLoginActivity.class);
        startActivity(intent);
    }
}
