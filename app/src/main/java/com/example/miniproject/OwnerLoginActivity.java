package com.example.miniproject;

import android.content.Intent;
import android.os.Bundle;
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
import com.google.firebase.auth.FirebaseUser;

public class OwnerLoginActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private TextInputLayout tilLoginEmail;
    private TextInputLayout tilLoginPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_login);

        mAuth = FirebaseAuth.getInstance();
        tilLoginEmail = findViewById(R.id.til_login_email);
        tilLoginPassword = findViewById(R.id.til_login_password);

        Button btnLogin = findViewById(R.id.btn_login);
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = tilLoginEmail.getEditText().getText().toString().trim();
                String password = tilLoginPassword.getEditText().getText().toString().trim();

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(OwnerLoginActivity.this, "Please enter both email and password", Toast.LENGTH_SHORT).show();
                    return;
                }

                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(OwnerLoginActivity.this, new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()) {
                                    // Sign in success, update UI with the signed-in user's information
                                    FirebaseUser user = mAuth.getCurrentUser();
                                    Toast.makeText(OwnerLoginActivity.this, "Login successful.", Toast.LENGTH_SHORT).show();
                                    Intent intent = new Intent(OwnerLoginActivity.this, OwnerDashboardActivity.class);
                                    intent.putExtra("USER_EMAIL", user.getEmail());
                                    startActivity(intent);
                                    finish(); // Optional: Finish the login activity so the user can't go back to it
                                } else {
                                    // If sign in fails, display a message to the user.
                                    Toast.makeText(OwnerLoginActivity.this, "Authentication failed: Email and password is wrong.",
                                            Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
            }
        });

        TextView tvForgotPassword = findViewById(R.id.tv_forgot_password);
        tvForgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(OwnerLoginActivity.this, OwnerForgotPasswordActivity.class);
                startActivity(intent);
            }
        });

        TextView tvCreateAccount = findViewById(R.id.tv_create_account);
        tvCreateAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(OwnerLoginActivity.this, OwnerSignupActivity.class);
                startActivity(intent);
            }
        });
    }
}
