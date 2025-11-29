package com.example.a8rmployeefinal.Authentication;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.a8rmployeefinal.Navigation.MainActivity;
import com.example.a8rmployeefinal.R;

public class LoginActivity extends AppCompatActivity {

    private EditText editTextAdminPin;
    private Button buttonLogin;
    private TextView validationMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        editTextAdminPin = findViewById(R.id.editTextAdminPin);
        buttonLogin = findViewById(R.id.buttonLogin);
        validationMessage = findViewById(R.id.validationMessage);

        // Disable button initially
        buttonLogin.setEnabled(false);

        editTextAdminPin.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // No action needed here
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String pinValue = s.toString();
                boolean hasLetter = pinValue.matches(".*[a-zA-Z].*");
                boolean hasNumber = pinValue.matches(".*\\d.*");

                if (hasLetter && hasNumber) {
                    buttonLogin.setEnabled(true);
                    validationMessage.setText("");
                } else {
                    buttonLogin.setEnabled(false);
                    if (!pinValue.isEmpty()) {
                        validationMessage.setText("PIN must contain letters and numbers.");
                    } else {
                        validationMessage.setText("");
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                // No action needed here
            }
        });

        buttonLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String pin = editTextAdminPin.getText().toString();

                if (pin.equals("admin123")) {
                    // --- NEW CODE: SAVE LOGIN STATE ---
                    // Get a reference to SharedPreferences
                    SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();

                    // Save a boolean flag indicating the user is logged in
                    editor.putBoolean("isLoggedIn", true);
                    editor.apply(); // Save the changes

                    // Navigate to the main activity as before
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    validationMessage.setText("Invalid PIN.");
                }
            }
        });
    }
}