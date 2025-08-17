package com.example.capstone.UI;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.capstone.R;
import com.example.capstone.database.AppDatabase;
import com.example.capstone.database.AppDatabaseSingleton;
import com.example.capstone.security.AuthService;

import java.util.concurrent.Executors;

public class SignUpActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_sign_up);

        AppDatabase db = AppDatabaseSingleton.get(this);
        AuthService auth = new AuthService(db.userDAO());

        EditText u = findViewById(R.id.etNewUsername);
        EditText p1 = findViewById(R.id.etNewPassword);
        EditText p2 = findViewById(R.id.etNewPassword2);
        Button create = findViewById(R.id.btnCreate);

        create.setOnClickListener(v -> {
            String user = u.getText().toString().trim();
            String s1 = p1.getText().toString();
            String s2 = p2.getText().toString();
            if (user.isEmpty() || s1.length() < 6 || !s1.equals(s2)) {
                Toast.makeText(this, "Check username and password (min 8, must match).", Toast.LENGTH_SHORT).show();
                return;
            }
            Executors.newSingleThreadExecutor().execute(() -> {
                boolean created = auth.signUp(user, s1.toCharArray());

                try {
                    boolean ok = auth.signUp(user, s1.toCharArray());
                    runOnUiThread(() -> {
                        if (created) {
                            android.widget.Toast.makeText(SignUpActivity.this, "Account created.", android.widget.Toast.LENGTH_SHORT).show();
                            android.content.Intent i = new android.content.Intent(SignUpActivity.this, com.example.capstone.UI.MainActivity.class);
                            i.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP | android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP);
                            startActivity(i);
                            finish();
                        } else {
                            android.widget.Toast.makeText(SignUpActivity.this, "Invalid credentials", android.widget.Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(this, "Error creating user.", Toast.LENGTH_SHORT).show());
                }
            });
        });
    }
}
