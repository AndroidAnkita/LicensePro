package com.example.licensebridge;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.licensebridge.databinding.ActivityLoginBinding;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;

    String ADMIN_ID="admin@2026";
    String ADMIN_PASS="Apogee@2026";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
       binding=ActivityLoginBinding.inflate(getLayoutInflater());
       View view=binding.getRoot();
       setContentView(view);

        SharedPreferences preferences=getSharedPreferences("app",MODE_PRIVATE);
        if (preferences.getBoolean("isLoggedIn", false)) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }
        binding.btnLogin.setOnClickListener(v -> {

            if (binding.etid.getText().toString().equals(ADMIN_ID) &&
                    binding.etpassword.getText().toString().equals(ADMIN_PASS)) {
                preferences.edit().putBoolean("isLoggedIn", true).apply();
                startActivity(new Intent(this, MainActivity.class));
                finish();

            } else {
                Toast.makeText(this,"Invalid Credentials",Toast.LENGTH_SHORT).show();
            }
        });

    }
}