package com.example.miniproject;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class OwnerSignupActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private TextInputLayout tilSignupName, tilSignupPhone, tilSignupEmail, tilSignupPassword, tilSignupConfirmPass;

    // Password validation pattern
    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^" +
                    "(?=.*[0-9])" +         // at least 1 digit
                    "(?=.*[a-z])" +         // at least 1 lower case letter
                    "(?=.*[A-Z])" +         // at least 1 upper case letter
                    "(?=.*[a-zA-Z])" +      // any letter
                    "(?=.*[@#$%^&+=])" +    // at least 1 special character
                    "(?=\\S+$)" +           // no white spaces
                    ".{8,}" +               // at least 8 characters
                    "$");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_signup);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tilSignupName = findViewById(R.id.til_signup_name);
        tilSignupPhone = findViewById(R.id.til_signup_phone);
        tilSignupEmail = findViewById(R.id.til_signup_email);
        tilSignupPassword = findViewById(R.id.til_signup_password);
        tilSignupConfirmPass = findViewById(R.id.til_signup_confirm_pass);

        Button btnFinishSignup = findViewById(R.id.btn_finish_signup);
        btnFinishSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createAccount();
            }
        });

        TextView tvBackToLogin = findViewById(R.id.tv_back_to_login);
        tvBackToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Intent to go back to OwnerLoginActivity
                Intent intent = new Intent(OwnerSignupActivity.this, OwnerLoginActivity.class);
                startActivity(intent);
            }
        });
    }

    private void createAccount() {
        final String name = tilSignupName.getEditText().getText().toString().trim();
        final String phone = tilSignupPhone.getEditText().getText().toString().trim();
        final String email = tilSignupEmail.getEditText().getText().toString().trim();
        String password = tilSignupPassword.getEditText().getText().toString().trim();
        String confirmPassword = tilSignupConfirmPass.getEditText().getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilSignupEmail.setError("Please enter a valid email address");
            tilSignupEmail.requestFocus();
            return;
        }

        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            tilSignupPassword.setError("Password is too weak. Must be 8+ chars with upper, lower, digit, and special char.");
            tilSignupPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            tilSignupConfirmPass.setError("Passwords do not match");
            tilSignupConfirmPass.requestFocus();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            String userId = mAuth.getCurrentUser().getUid();
                            // Store additional user details in Firestore
                            Map<String, Object> user = new HashMap<>();
                            user.put("name", name);
                            user.put("phone", phone);
                            user.put("email", email);
                            user.put("role", "owner"); // Add role for owner

                            db.collection("Owners").document(userId)
                                    .set(user)
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(OwnerSignupActivity.this, "Sign up successful.", Toast.LENGTH_SHORT).show();
                                        // Navigate to Login screen after successful signup
                                        Intent intent = new Intent(OwnerSignupActivity.this, OwnerLoginActivity.class);
                                        startActivity(intent);
                                        finish();
                                    })
                                    .addOnFailureListener(e -> Toast.makeText(OwnerSignupActivity.this, "Error storing user data.", Toast.LENGTH_SHORT).show());
                        } else {
                            // If sign up fails, display a message to the user.
                            Toast.makeText(OwnerSignupActivity.this, "Authentication failed: " + task.getException().getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }
}
