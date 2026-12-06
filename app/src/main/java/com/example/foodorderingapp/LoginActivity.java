package com.example.foodorderingapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText userName, userEmail, userPassword;
    Button registerButton;
    TextView loginText;

    SharedPreferences preferences;

    boolean isLoginMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        userName = findViewById(R.id.userName);
        userEmail = findViewById(R.id.userEmail);
        userPassword = findViewById(R.id.userPassword);

        registerButton = findViewById(R.id.registerButton);
        loginText = findViewById(R.id.loginText);

        preferences = getSharedPreferences(
                "FoodieAccount", MODE_PRIVATE);

        registerButton.setOnClickListener(v -> {
            if (isLoginMode) {
                loginUser();
            } else {
                registerUser();
            }
        });

        loginText.setOnClickListener(v -> {
            isLoginMode = !isLoginMode;

            if (isLoginMode) {
                userName.setVisibility(android.view.View.GONE);
                registerButton.setText("Login");
                loginText.setText("New user? Create Account");
            } else {
                userName.setVisibility(android.view.View.VISIBLE);
                registerButton.setText("Create Account");
                loginText.setText("Already have an account? Login");
            }

            userPassword.setText("");
        });
    }

    private void registerUser() {

        String name = userName.getText().toString().trim();
        String email = userEmail.getText().toString().trim();
        String password = userPassword.getText().toString();

        if (name.isEmpty() || email.isEmpty()
                || password.isEmpty()) {
            Toast.makeText(this,
                    "Please fill all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email).matches()) {
            userEmail.setError("Enter a valid email");
            return;
        }

        if (password.length() < 6) {
            userPassword.setError(
                    "Password must contain at least 6 characters");
            return;
        }

        preferences.edit()
                .putString("name", name)
                .putString("email", email)
                .putString("password", password)
                .apply();

        new AlertDialog.Builder(this)
                .setTitle("Registration Successful")
                .setMessage("Your account has been created!")
                .setPositiveButton("Continue", (dialog, which) -> {
                    openHome();
                })
                .show();
    }

    private void loginUser() {

        String email = userEmail.getText().toString().trim();
        String password = userPassword.getText().toString();

        String savedEmail = preferences.getString("email", "");
        String savedPassword =
                preferences.getString("password", "");

        if (email.equals(savedEmail)
                && password.equals(savedPassword)
                && !email.isEmpty()) {

            Toast.makeText(this,
                    "Login successful!",
                    Toast.LENGTH_SHORT).show();

            openHome();

        } else {
            Toast.makeText(this,
                    "Invalid email or password",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void openHome() {

        Intent intent = new Intent(
                LoginActivity.this, MainActivity.class);

        startActivity(intent);
        finish();
    }
}