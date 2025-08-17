package com.example.capstone.UI;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.capstone.R;
import com.example.capstone.database.Repository;
import com.example.capstone.entities.excursions;
import com.example.capstone.entities.vacations;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class VacationList extends AppCompatActivity {

    private final SimpleDateFormat DATE_FMT = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
    private final java.text.SimpleDateFormat DATE_FMT_LONG = new java.text.SimpleDateFormat("MM/dd/yyyy", java.util.Locale.US);
    private final java.text.SimpleDateFormat DATE_FMT_SHORT = new java.text.SimpleDateFormat("MM/dd/yy", java.util.Locale.US);
    Repository repository;
    private EditText etKeyword, etStart, etEnd;
    private Button btnClear;
    private VacationAdapter adapter;
    private java.util.List<vacations> allVacations = new java.util.ArrayList<>();
    private java.util.List<excursions> allExcursions = new java.util.ArrayList<>();
    private java.util.List<vacations> filteredVacations = new java.util.ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_list);

        repository = new Repository(getApplication());
        allVacations = repository.getAllVacations();
        allExcursions = repository.getAllExcursions();
        filteredVacations = new java.util.ArrayList<>(allVacations);

        RecyclerView rvVacations = findViewById(R.id.rvVacations);
        rvVacations.setLayoutManager(new LinearLayoutManager(this));


        adapter = new VacationAdapter(this);
        adapter.setVacations(filteredVacations);
        rvVacations.setAdapter(adapter);

        RecyclerView recyclerView = findViewById(R.id.rvVacations);
        final VacationAdapter vacationAdapter = new VacationAdapter(this);
        recyclerView.setAdapter(vacationAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        vacationAdapter.setVacations(allVacations);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                com.example.capstone.security.SessionManager.logout(VacationList.this);
                finish();

                Intent i = new Intent(VacationList.this, com.example.capstone.UI.MainActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);

                finish();
            }
        });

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

        if (item.getItemId() == R.id.action_search) {
            Intent i = new Intent(this, SearchResultsActivity.class);
            startActivity(i);
            return true;
        }

        if (item.getItemId() == R.id.addSampleVacations) {
            Repository repo = new Repository(getApplication());

            repo.insert(new vacations(1, "Hawaii Getaway", "Ko Olina Resort", 2500.00, "01/10/26", "01/17/26"));
            repo.insert(new vacations(2, "Alaska Cruise", "Inside Passage Cruise Ship", 3000.00, "06/05/26", "06/12/26"));
            repo.insert(new vacations(3, "European Adventure", "Hotel Le Meurice", 4500.00, "03/15/26", "03/25/26"));
            repo.insert(new vacations(4, "Tokyo Spring Festival", "Imperial Hotel Tokyo", 3800.00, "04/01/26", "04/10/26"));
            repo.insert(new vacations(5, "Mediterranean Cruise", "Oceania Riviera Cruise Ship", 5200.00, "05/20/26", "05/30/26"));
            repo.insert(new vacations(6, "Australian Outback", "Longitude 131° Luxury Lodge", 4100.00, "08/12/26", "08/22/26"));
            repo.insert(new vacations(7, "South African Safari", "Singita Lebombo Lodge", 5600.00, "09/05/26", "09/15/26"));
            repo.insert(new vacations(8, "Bali Beach Retreat", "The Legian Bali Resort", 3000.00, "10/02/26", "10/12/26"));
            repo.insert(new vacations(9, "New York City Escape", "The Plaza Hotel", 2200.00, "11/18/26", "11/24/26"));
            repo.insert(new vacations(10, "Caribbean All-Inclusive", "Secrets Cap Cana Resort", 2800.00, "12/05/26", "12/12/26"));
            repo.insert(new vacations(11, "Canadian Rockies Trip", "Fairmont Banff Springs", 3400.00, "01/14/27", "01/21/27"));
            repo.insert(new vacations(12, "Greek Island Hopping", "Canaves Oia Suites", 4600.00, "02/10/27", "02/20/27"));
            repo.insert(new vacations(13, "Iceland Northern Lights", "Hotel Rangá", 3700.00, "03/03/27", "03/10/27"));
            repo.insert(new vacations(14, "Hawaiian Volcano Tour", "Volcano House Hotel", 3500.00, "04/14/27", "04/21/27"));
            repo.insert(new vacations(15, "Thailand Food Tour", "Mandarin Oriental Bangkok", 2900.00, "05/08/27", "05/18/27"));


            List<vacations> allVacations = repository.getAllVacations();
            RecyclerView recyclerView = findViewById(R.id.rvVacations);
            final VacationAdapter vacationAdapter = new VacationAdapter(this);
            recyclerView.setAdapter(vacationAdapter);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            vacationAdapter.setVacations(allVacations);

            return true;
        }
        int id = item.getItemId();

        if (id == R.id.action_full_report) {

            Intent i = new Intent(VacationList.this, FullReportActivity.class);
            startActivity(i);
            return true;
        }
        if (item.getItemId() == android.R.id.home) {
            com.example.capstone.security.SessionManager.logout(this);
            Intent i = new Intent(this, com.example.capstone.UI.MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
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

    private void showDatePickerInto(EditText target) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        new android.app.DatePickerDialog(
                this,
                (android.widget.DatePicker view, int y, int m, int d) -> {
                    java.util.Calendar c = java.util.Calendar.getInstance();
                    c.set(y, m, d, 0, 0, 0);
                    target.setText(DATE_FMT_LONG.format(c.getTime()));
                    applyFilters();
                },
                cal.get(java.util.Calendar.YEAR),
                cal.get(java.util.Calendar.MONTH),
                cal.get(java.util.Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void applyFilters() {
        String kw = (etKeyword == null) ? "" : etKeyword.getText().toString().trim().toLowerCase(java.util.Locale.US);
        java.util.Date start = parseOrNull(etStart == null ? null : etStart.getText().toString());
        java.util.Date end = parseOrNull(etEnd == null ? null : etEnd.getText().toString());

        filteredVacations.clear();

        java.util.List<vacations> source = (allVacations == null)
                ? java.util.Collections.emptyList()
                : allVacations;

        for (vacations v : source) {
            boolean match = true;

            // keyword search
            if (!kw.isEmpty()) {
                boolean kwHit = safeLower(getVacationTitle(v)).contains(kw);

                if (!kwHit && allExcursions != null) {
                    int vid = getVacationId(v);
                    for (excursions ex : allExcursions) {
                        if (getExcursionId(ex) == vid) {
                            if (safeLower(getExcursionTitle(ex)).contains(kw)) {
                                kwHit = true;
                                break;
                            }
                        }
                    }
                }
                match = kwHit;
            }

            if (match && (start != null || end != null)) {
                boolean dateHit = vacationOverlaps(v, start, end) || anyExcursionInRange(v, start, end);
                match = dateHit;
            }

            if (match) filteredVacations.add(v);
        }

        adapter.setVacations(filteredVacations);
    }

    private String getVacationTitle(vacations v) {
        return v.getTitle();
    }

    private int getVacationId(vacations v) {
        return v.vacationsID;
    }

    private String getVacationStart(vacations v) {
        return v.getStartDate();
    }

    private String getVacationEnd(vacations v) {
        return v.getEndDate();
    }

    private int getExcursionId(excursions e) {
        return e.getExcursionsID();
    }

    private String getExcursionTitle(excursions e) {
        return e.getExcursionTitle();
    }

    private String getExcursionDate(excursions e) {
        return e.getExcursionDate();
    }


    private boolean vacationOverlaps(vacations vacationEntry, Date start, Date end) {
        Date vacationStart = parseOrNull(getVacationStart(vacationEntry));
        Date vacationEnd = parseOrNull(getVacationEnd(vacationEntry));
        if (vacationStart == null && vacationEnd == null) return false;

        if (vacationStart == null) vacationStart = vacationEnd;
        if (vacationEnd == null) vacationEnd = vacationStart;

        Date rangeStart = (start != null) ? start : new Date(Long.MIN_VALUE);
        Date rangeEnd = (end != null) ? end : new Date(Long.MAX_VALUE);

        return !(vacationEnd.before(rangeStart) || vacationStart.after(rangeEnd));
    }

    private boolean anyExcursionInRange(vacations v, Date start, Date end) {
        if (allExcursions == null) return false;
        int vid = getVacationId(v);

        Date startDate = (start != null) ? start : new Date(Long.MIN_VALUE);
        Date endDate = (end != null) ? end : new Date(Long.MAX_VALUE);

        for (excursions ex : allExcursions) {
            if (getExcursionId(ex) == vid) {
                Date date = parseOrNull(getExcursionDate(ex));
                if (date != null && !date.before(startDate) && !date.after(endDate)) return true;
            }
        }
        return false;
    }

    private java.util.Date parseOrNull(String str) {
        if (str == null) return null;
        String s = str.trim();
        if (s.isEmpty()) return null;
        try {
            return DATE_FMT_LONG.parse(s);
        } catch (Exception ignore) {
        }
        try {
            return DATE_FMT_SHORT.parse(s);
        } catch (Exception ignore) {
        }
        return null;
    }


    private String safeLower(String string) {
        return (string == null) ? "" : string.toLowerCase(Locale.US);
    }

}
