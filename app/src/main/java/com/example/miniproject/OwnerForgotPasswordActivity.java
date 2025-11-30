package com.example.miniproject;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import android.content.Intent;

public class OwnerForgotPasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_forgot_password);

        Button btnSendReset = findViewById(R.id.btn_send_reset);
        btnSendReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle reset link logic here
                Toast.makeText(OwnerForgotPasswordActivity.this, "Reset Link Sent", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
