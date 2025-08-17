package com.example.capstone.UI;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.example.capstone.R;
import com.example.capstone.database.AppDatabase;
import com.example.capstone.database.AppDatabaseSingleton;
import com.example.capstone.security.AuthService;

public class MainActivity extends AppCompatActivity {
    private AuthService auth;
    private AppDatabase appDatabase;
    private AuthService authService;
    private EditText etUser, etPass;
    private Button btnLogin, btnSignUp;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        appDatabase = AppDatabaseSingleton.get(this);
        authService = new AuthService(appDatabase.userDAO());

        etUser = findViewById(R.id.etUsername);
        etPass = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.button);
        btnSignUp = findViewById(R.id.btnSignUp);

        btnLogin.setOnClickListener(v -> {
            String user = etUser.getText().toString();
            char[] pass = etPass.getText().toString().toCharArray();

            java.util.concurrent.Executors.newSingleThreadExecutor().execute(() -> {
                boolean ok = authService.login(user, pass);
                runOnUiThread(() -> {
                    if (ok) {
                        com.example.capstone.security.SessionManager.setLoggedIn(this, user.trim().toLowerCase());
                        startActivity(new Intent(this, VacationList.class));
                    } else {
                        android.widget.Toast.makeText(this,
                                "Invalid credentials.",
                                android.widget.Toast.LENGTH_SHORT).show();
                    }
                });
            });
        });

        btnSignUp.setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class))
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        clearLoginForm();
    }

    private void clearLoginForm() {
        EditText etUser = findViewById(R.id.etUsername);
        EditText etPass = findViewById(R.id.etPassword);
        if (etUser != null) etUser.setText("");
        if (etPass != null) etPass.setText("");
        if (etUser != null) etUser.requestFocus();
    }
}
