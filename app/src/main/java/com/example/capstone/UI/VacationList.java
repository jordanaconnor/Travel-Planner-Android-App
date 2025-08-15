package com.example.capstone.UI;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.capstone.R;
import com.example.capstone.database.Repository;
import com.example.capstone.entities.vacations;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.List;

public class VacationList extends AppCompatActivity {

    Repository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_list);

        repository = new Repository(getApplication());
        List<vacations> allVacations = repository.getAllVacations();

        RecyclerView recyclerView = findViewById(R.id.rvVacations);
        final VacationAdapter vacationAdapter = new VacationAdapter(this);
        recyclerView.setAdapter(vacationAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        vacationAdapter.setVacations(allVacations);

        ExtendedFloatingActionButton fab = findViewById(R.id.fabAddVacation);
        fab.setOnClickListener(v -> {
            Intent i = new Intent(VacationList.this, VacationDetails.class);
            i.putExtra("vacationId", -1);
            startActivity(i);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vacationlist, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }

//        if (item.getItemId() == R.id.addVacation) {
//            startActivity(new Intent(this, VacationDetails.class)); // new empty form
//            return true;
//        }

        if (item.getItemId() == R.id.addSampleVacations) {
            Repository repo = new Repository(getApplication());

            repo.insert(new vacations(1, "Hawaii Getaway", "Ko Olina", 2500.00, "01/10/26", "01/17/26"));
            repo.insert(new vacations(2, "Alaska Cruise",  "Inside Passage", 3000.00, "06/05/26", "06/12/26"));

            List<vacations> allVacations = repository.getAllVacations();
            RecyclerView recyclerView = findViewById(R.id.rvVacations);
            final VacationAdapter vacationAdapter = new VacationAdapter(this);
            recyclerView.setAdapter(vacationAdapter);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            vacationAdapter.setVacations(allVacations);

            return true;
        }
        return super.onOptionsItemSelected(item);

    }

    @Override
    protected void onResume() {
        super.onResume();
        List<vacations> allVacations = repository.getAllVacations();
        RecyclerView recyclerView = findViewById(R.id.rvVacations);
        final VacationAdapter vacationAdapter = new VacationAdapter(this);
        recyclerView.setAdapter(vacationAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        vacationAdapter.setVacations(allVacations);
    }
}
