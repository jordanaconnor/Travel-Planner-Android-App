package com.example.capstone.UI;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.example.capstone.R;
import com.example.capstone.database.Repository;
import com.example.capstone.entities.vacations;

public class VacationNotes extends AppCompatActivity {

    private Repository repository;
    private int vacationId = -1;
    private vacations currentVacation;
    private EditText etNotes;
    private boolean discardChanges = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_notes);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        repository = new Repository(getApplication());
        etNotes = findViewById(R.id.etNotes);
        Button btnCancel = findViewById(R.id.btnCancelNotes);

        vacationId = getIntent().getIntExtra("vacationId", -1);
        if (vacationId == -1) {
            Toast.makeText(this, "Please save the vacation first.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentVacation = repository.getVacationById(vacationId);
        if (currentVacation != null) {
            etNotes.setText(currentVacation.getNotes() == null ? "" : currentVacation.getNotes());
        }

        btnCancel.setOnClickListener(v -> {
            discardChanges = true;
            finish();
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (!discardChanges && currentVacation != null) {
                    currentVacation.setNotes(etNotes.getText().toString());
                    repository.update(currentVacation);
                }
                finish();
            }
        });

    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
