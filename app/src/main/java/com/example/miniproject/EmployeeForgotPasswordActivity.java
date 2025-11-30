package com.example.miniproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class EmployeeForgotPasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_forgot_password);

        final EditText etResetMobile = findViewById(R.id.et_reset_mobile);
        final Button btnSendOtp = findViewById(R.id.btn_send_otp);
        final EditText etOtp = findViewById(R.id.et_otp);
        final Button btnVerifyOtp = findViewById(R.id.btn_verify_otp);
        final EditText etNewPassword = findViewById(R.id.et_new_password);
        final EditText etConfirmPassword = findViewById(R.id.et_confirm_password);
        final Button btnConfirmPassword = findViewById(R.id.btn_confirm_password);
        TextView tvBackToLoginEmp = findViewById(R.id.tv_back_to_login_emp);

        btnSendOtp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle OTP sending logic here
                Toast.makeText(EmployeeForgotPasswordActivity.this, "OTP Sent", Toast.LENGTH_SHORT).show();
                etResetMobile.setVisibility(View.GONE);
                btnSendOtp.setVisibility(View.GONE);
                etOtp.setVisibility(View.VISIBLE);
                btnVerifyOtp.setVisibility(View.VISIBLE);
            }
        });

        btnVerifyOtp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle OTP verification logic here
                Toast.makeText(EmployeeForgotPasswordActivity.this, "OTP Verified", Toast.LENGTH_SHORT).show();
                etOtp.setVisibility(View.GONE);
                btnVerifyOtp.setVisibility(View.GONE);
                etNewPassword.setVisibility(View.VISIBLE);
                etConfirmPassword.setVisibility(View.VISIBLE);
                btnConfirmPassword.setVisibility(View.VISIBLE);
            }
        });

        btnConfirmPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle password confirmation logic here
                Toast.makeText(EmployeeForgotPasswordActivity.this, "Password Changed Successfully", Toast.LENGTH_SHORT).show();
            }
        });

        tvBackToLoginEmp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(EmployeeForgotPasswordActivity.this, EmployeeLoginActivity.class);
                startActivity(intent);
            }
        });
    }
}
