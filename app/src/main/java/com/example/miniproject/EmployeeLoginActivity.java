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
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EmployeeLoginActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private EditText etEmployeeId;
    private EditText etEmployeePass;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        etEmployeeId = findViewById(R.id.et_employee_id);
        etEmployeePass = findViewById(R.id.et_employee_pass);

        Button btnEmployeeSignIn = findViewById(R.id.btn_employee_signin);
        btnEmployeeSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String employeeId = etEmployeeId.getText().toString().trim();
                String password = etEmployeePass.getText().toString().trim();

                if (employeeId.isEmpty() || password.isEmpty()) {
                    Toast.makeText(EmployeeLoginActivity.this, "Please enter both ID and password", Toast.LENGTH_SHORT).show();
                    return;
                }

                String email = employeeId + "@example.com";

                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(EmployeeLoginActivity.this, new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()) {
                                    // Sign in success, update UI with the signed-in user's information
                                    FirebaseUser user = mAuth.getCurrentUser();
                                    Toast.makeText(EmployeeLoginActivity.this, "Login successful.", Toast.LENGTH_SHORT).show();
                                    recordAttendance(employeeId);
                                    Intent intent = new Intent(EmployeeLoginActivity.this, EmployeeDashboardActivity.class);
                                    startActivity(intent);
                                    finish();
                                } else {
                                    // If sign in fails, display a message to the user.
                                    Toast.makeText(EmployeeLoginActivity.this, "Authentication failed: Wrong ID or password.",
                                            Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
            }
        });

        TextView tvEmployeeForgotPass = findViewById(R.id.tv_employee_forgot_pass);
        tvEmployeeForgotPass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(EmployeeLoginActivity.this, EmployeeForgotPasswordActivity.class);
                startActivity(intent);
            }
        });
    }

    private void recordAttendance(String employeeId) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String date = sdf.format(new Date());
        String docId = employeeId + "_" + date;

        Attendance attendance = new Attendance(employeeId, "present", "Working");

        db.collection("Attendance").document(docId)
                .set(attendance)
                .addOnSuccessListener(aVoid -> {
                    // Attendance recorded successfully
                })
                .addOnFailureListener(e -> {
                    // Handle error
                });
    }
}
