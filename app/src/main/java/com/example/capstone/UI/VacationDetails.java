package com.example.capstone.UI;

import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.StrictMode;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.capstone.R;
import com.example.capstone.database.Repository;
import com.example.capstone.entities.vacations;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.firebase.appcheck.interop.BuildConfig;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;

//Example of inheritance.
public class VacationDetails extends AppCompatActivity {

    private static final String DATE_PATTERN = "MM/dd/yy";
    private static final java.text.SimpleDateFormat DATE_FORMAT = new java.text.SimpleDateFormat("MM/dd/yy", java.util.Locale.US);
    private final ExecutorService dbExec = Executors.newSingleThreadExecutor();
    private EditText etTitle, etLodging, etStart, etEnd;
    private Repository repository;
    private int vacationId = -1;
    private ExcursionAdapter excursionAdapter;

    //Example of method overriding polymorphism.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_detail);

        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(
                    new StrictMode.ThreadPolicy.Builder()
                            .detectAll()
                            .penaltyLog()
                            .build()
            );
        }

        repository = new Repository(getApplication());

        vacationId = getIntent().getIntExtra("vacationId", -1);
        if (savedInstanceState != null) {
            vacationId = savedInstanceState.getInt("vacationId", vacationId);
        }
        bindVacation();
        refreshExcursionsList();

        etTitle = findViewById(R.id.etTitle);
        etLodging = findViewById(R.id.etLodging);
        etStart = findViewById(R.id.editStartDate);
        etEnd = findViewById(R.id.editEndDate);
        hookDatePicker(etStart);
        hookDatePicker(etEnd);

        Button btnNotes = findViewById(R.id.btnNotes);
        btnNotes.setOnClickListener(v -> {
            if (vacationId == -1) {
                Toast.makeText(this, "Save the vacation first.", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent i = new Intent(this, VacationNotes.class);
            i.putExtra("vacationId", vacationId);
            startActivity(i);
        });


        ExtendedFloatingActionButton fab = findViewById(R.id.fabAddExcursion);
        fab.setOnClickListener(v -> {
            if (vacationId == -1) {
                Toast.makeText(this, "Save the vacation first.", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(this, ExcursionDetails.class);
            intent.putExtra("vacationId", vacationId);
            intent.putExtra("vacStart", etStart.getText().toString().trim());
            intent.putExtra("vacEnd", etEnd.getText().toString().trim());
            intent.putExtra("vacTitle", etTitle.getText().toString().trim());
            startActivity(intent);
        });

        if (vacationId != -1) {
            dbExec.execute(() -> {
                vacations vac =
                        repository.getVacationById(vacationId);

                runOnUiThread(() -> {
                    if (vac != null) {
                        etTitle.setText(vac.getTitle());
                        etLodging.setText(vac.getLodging());
                        etStart.setText(vac.getStartDate());
                        etEnd.setText(vac.getEndDate());
                    }
                });
            });
        }


        //Excursions list
        RecyclerView excursionRv = findViewById(R.id.rvExcursions);
        excursionRv.setLayoutManager(new LinearLayoutManager(this));
        excursionAdapter = new ExcursionAdapter(this);
        excursionRv.setAdapter(excursionAdapter);
        refreshExcursions();

        excursionAdapter.setOnItemClickListener(item -> {
            Intent i = new Intent(this, ExcursionDetails.class);
            i.putExtra("vacationId", vacationId);
            i.putExtra("excursionId", item.getExcursionsID());
            startActivity(i);
        });


        // Save button
        findViewById(R.id.btnSave).setOnClickListener(v -> saveAndClose());
        //  delete
        findViewById(R.id.btnDelete).setOnClickListener(v -> deleteAndClose());

        Button btnDelete = findViewById(R.id.btnDelete);
        btnDelete.setOnClickListener(v -> attemptDeleteVacation());

        vacationId = getIntent().getIntExtra("vacationId", -1);
        if (savedInstanceState != null) {
            vacationId = savedInstanceState.getInt("vacationId", vacationId);
        }
        bindVacation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (vacationId != -1) {
            bindVacation();
            refreshExcursionsList();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putInt("vacationId", vacationId);
        super.onSaveInstanceState(outState);
    }

    private void bindVacation() {
        if (vacationId == -1) return;

        dbExec.execute(() -> {
            com.example.capstone.entities.vacations vacation = repository.getVacationById(vacationId);
            java.util.List<com.example.capstone.entities.excursions> ex = repository.getExcursionsForVacation(vacationId);

            runOnUiThread(() -> {
                if (vacation == null) return;

                etTitle.setText(vacation.getTitle());
                etLodging.setText(vacation.getLodging());
                etStart.setText(vacation.getStartDate());
                etEnd.setText(vacation.getEndDate());

                if (excursionAdapter != null) {
                    excursionAdapter.setExcursions(ex);
                }
            });
        });
    }

    private SimpleDateFormat strictDateFormat() {
        SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_PATTERN, Locale.US);
        dateFormat.setLenient(false);
        Calendar pivot = Calendar.getInstance();
        pivot.set(2000, Calendar.JANUARY, 1);
        dateFormat.set2DigitYearStart(pivot.getTime());
        return dateFormat;
    }

    private boolean isValidDate(String text) {
        try {
            strictDateFormat().parse(text);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    private Date parseDate(String text) throws ParseException {
        return strictDateFormat().parse(text);
    }

    private void attemptDeleteVacation() {
        if (vacationId == -1) {
            finish();
            return;
        }

        int childCount = repository.countExcursionsForVacation(vacationId);
        if (childCount > 0) {
            new AlertDialog.Builder(this)
                    .setTitle("Cannot delete vacation")
                    .setMessage("This vacation has " + childCount + " excursion(s). Delete them first.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        vacations vac = repository.getVacationById(vacationId);
        if (vac != null) {
            repository.delete(vac);
            Toast.makeText(this, "Vacation deleted", Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    private void refreshExcursions() {
        if (vacationId == -1) {
            if (excursionAdapter != null) excursionAdapter.setExcursions(null);
            return;
        }

        dbExec.execute(() -> {
            java.util.List<com.example.capstone.entities.excursions> list = repository.getExcursionsForVacation(vacationId);

            runOnUiThread(() -> {
                if (excursionAdapter != null) excursionAdapter.setExcursions(list);
            });
        });
    }

    private void saveAndClose() {
        String title = etTitle.getText().toString().trim();
        String lodging = etLodging.getText().toString().trim();
        String start = etStart.getText().toString().trim();
        String end = etEnd.getText().toString().trim();

        SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yy", Locale.US);
        dateFormat.setLenient(false);

        try {
            Date startDate = dateFormat.parse(start);
            Date endDate = dateFormat.parse(end);

            if (!endDate.after(startDate)) {
                etEnd.setError("End date must be after start date");
                etEnd.requestFocus();
                return;
            }
        } catch (ParseException pe) {
            etEnd.setError("Use MM/DD/YY");
            etEnd.requestFocus();
            return;
        }

        if (title.isEmpty()) {
            etTitle.setError("Required");
            etTitle.requestFocus();
            return;
        }
        if (lodging.isEmpty()) {
            etLodging.setError("Required");
            etLodging.requestFocus();
            return;
        }
        if (!isValidDate(start)) {
            etStart.setError("Use MM/DD/YY");
            etStart.requestFocus();
            return;
        }
        if (!isValidDate(end)) {
            etEnd.setError("Use MM/DD/YY");
            etEnd.requestFocus();
            return;
        }

        try {
            Date date = parseDate(start);
            Date de = parseDate(end);
            if (date.after(de)) {
                etEnd.setError("End must be after start");
                etEnd.requestFocus();
                return;
            }
        } catch (ParseException ex) {
            ex.printStackTrace();
        }

        double price = 0.0;

        int id = vacationId;
        if (id == -1) {
            List<vacations> all = repository.getAllVacations();

            if (all == null || all.size() == 0) {
                id = 1;
            } else {
                vacations lastVacation = all.get(all.size() - 1);
                id = lastVacation.vacationsID + 1;
            }
        }

        vacations v = new vacations(id, title, lodging, price, start, end);
        if (vacationId == -1) {
            repository.insert(v);
            vacationId = id;
            Toast.makeText(this, "Vacation saved.", Toast.LENGTH_SHORT).show();
        } else {
            repository.update(v);
            Toast.makeText(this, "Vacation updated.", Toast.LENGTH_SHORT).show();
        }
        refreshExcursions();
    }

    private void deleteAndClose() {
        if (vacationId == -1) {
            finish();
            return;
        }
        vacations vac = repository.getVacationById(vacationId);
        if (vac != null) repository.delete(vac);
        finish();
    }

    private void refreshExcursionsList() {
        if (vacationId == -1) return;

        dbExec.execute(() -> {
            java.util.List<com.example.capstone.entities.excursions> list = repository.getExcursionsForVacation(vacationId);

            runOnUiThread(() -> {
                if (excursionAdapter != null) excursionAdapter.setExcursions(list);
            });
        });
    }

    private void hookDatePicker(EditText target) {
        target.setFocusable(false);
        target.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    (view, y, m, d) -> {
                        Calendar picked = Calendar.getInstance();
                        picked.set(y, m, d);
                        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MM/dd/yy", Locale.US);
                        simpleDateFormat.setLenient(false);
                        target.setText(simpleDateFormat.format(picked.getTime()));
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.show();
        });
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vacation_details, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == R.id.notifyStart) {
            String title = etTitle.getText().toString().trim();
            String date = ((android.widget.EditText) findViewById(R.id.editStartDate)).getText().toString().trim();
            return scheduleNotify(date, title + " is starting");
        }
        if (item.getItemId() == R.id.notifyEnd) {
            String title = etTitle.getText().toString().trim();
            String date = ((android.widget.EditText) findViewById(R.id.editEndDate)).getText().toString().trim();
            return scheduleNotify(date, title + " is ending");
        }
        if (item.getItemId() == R.id.shareVacation) {
            shareVacationDetails();
            return true;
        }
        //Add sample excursions
        if (item.getItemId() == R.id.addSampleExcursions) {
            if (vacationId == -1) {
                String titleText = etTitle.getText().toString().trim();
                String startDateString = ((android.widget.EditText) findViewById(R.id.editStartDate)).getText().toString().trim();
                String endDateString = ((android.widget.EditText) findViewById(R.id.editEndDate)).getText().toString().trim();

                java.util.Date start = parseDateOrNull(startDateString);
                java.util.Date end = parseDateOrNull(endDateString);
                if (start == null || end == null || !end.after(start)) {
                    android.widget.Toast.makeText(this, "Save the vacation first (valid start/end dates required).", android.widget.Toast.LENGTH_SHORT).show();
                    return true;
                }

                android.widget.Toast.makeText(this, "Please save the vacation, then add excursions.", android.widget.Toast.LENGTH_SHORT).show();
                return true;
            }

            com.example.capstone.entities.vacations vac = repository.getVacationById(vacationId);
            String startDateString;
            if (vac != null) {
                startDateString = vac.getStartDate();
            } else {
                EditText startDateField = findViewById(R.id.editStartDate);
                startDateString = startDateField.getText().toString().trim();
            }
            String endDateString;
            if (vac != null) {
                endDateString = vac.getEndDate();
            } else {
                EditText endDateField = findViewById(R.id.editEndDate);
                endDateString = endDateField.getText().toString().trim();
            }

            java.util.Date start = parseDateOrNull(startDateString);
            java.util.Date end = parseDateOrNull(endDateString);

            if (start == null || end == null || !end.after(start)) {
                android.widget.Toast.makeText(this, "Please ensure start/end dates are valid.", android.widget.Toast.LENGTH_SHORT).show();
                return true;
            }

            java.util.List<String> dates = pickDatesInside(start, end, 5);

            java.util.List<String> titles = java.util.Arrays.asList(
                    "City Walk",
                    "Boat Tour",
                    "Landmark Tour",
                    "Fishing",
                    "Bike Tour"
            );

            int n = Math.min(titles.size(), dates.size());

            for (int i = 0; i < n; i++) {
                com.example.capstone.entities.excursions ex = new com.example.capstone.entities.excursions();
                ex.vacationsID = vacationId;
                ex.setExcursionTitle(titles.get(i));
                ex.setExcursionDate(dates.get(i));
                repository.insert(ex);
            }
            refreshExcursions();
            android.widget.Toast.makeText(this, "Sample excursions added.", android.widget.Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private java.util.Date parseDateOrNull(String s) {
        try {
            DATE_FORMAT.setLenient(false);
            return DATE_FORMAT.parse(s);
        } catch (Exception e) {
            return null;
        }
    }

    private String format(java.util.Date d) {
        return DATE_FORMAT.format(d);
    }

    private java.util.List<String> pickDatesInside(java.util.Date start, java.util.Date end, int count) {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (start == null || end == null || !end.after(start)) {
            return out;
        }
        long startMs = start.getTime();
        long endMs = end.getTime();
        long span = endMs - startMs;
        for (int i = 0; i < count; i++) {
            double t = (count == 1) ? 0.5 : (double) i / (double) (count - 1);
            long ms = Math.round(startMs + t * span);
            out.add(format(new java.util.Date(ms)));
        }
        return out;
    }

    private boolean scheduleNotify(String dateText, String message) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MM/dd/yy", Locale.US);
        Date myDate = null;
        try {
            myDate = simpleDateFormat.parse(dateText);
        } catch (ParseException e) {
            if (etStart != null && dateText.equals(etStart.getText().toString().trim())) {
                etStart.setError("Use MM/DD/YY");
            } else if (etEnd != null) {
                etEnd.setError("Use MM/DD/YY");
            }
            return true;
        }

        try {
            long trigger = myDate.getTime();

            Intent intent = new Intent(VacationDetails.this, MyReceiver.class);
            intent.putExtra("key", message);

            int requestCode = ThreadLocalRandom.current().nextInt(0, 1000);
            PendingIntent sender = PendingIntent.getBroadcast(
                    VacationDetails.this,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null) {
                alarmManager.set(AlarmManager.RTC_WAKEUP, trigger, sender);
            }

            Toast.makeText(this, "Alert set for " + dateText, Toast.LENGTH_SHORT).show();
            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
            return true;
        }
    }

    private void shareVacationDetails() {
        String title = ((android.widget.EditText) findViewById(R.id.etTitle)).getText().toString().trim();
        String lodging = ((android.widget.EditText) findViewById(R.id.etLodging)).getText().toString().trim();
        String start = ((android.widget.EditText) findViewById(R.id.editStartDate)).getText().toString().trim();
        String end = ((android.widget.EditText) findViewById(R.id.editEndDate)).getText().toString().trim();

        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("Vacation: ").append(title.isEmpty() ? "(Untitled)" : title).append("\n");
        stringBuilder.append("Lodging: ").append(lodging.isEmpty() ? "-" : lodging).append("\n");
        stringBuilder.append("Start: ").append(start.isEmpty() ? "-" : start).append("\n");
        stringBuilder.append("End: ").append(end.isEmpty() ? "-" : end).append("\n");

        try {
            java.util.List<com.example.capstone.entities.excursions> ex =
                    repository.getExcursionsForVacation(vacationId);
            if (ex != null && !ex.isEmpty()) {
                stringBuilder.append("\nExcursions:\n");
                for (com.example.capstone.entities.excursions e : ex) {
                    stringBuilder.append("• ").append(e.getExcursionTitle())
                            .append(" (").append(e.getExcursionDate()).append(")")
                            .append("\n");
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        String subject = "Vacation Details: " + (title.isEmpty() ? "Trip" : title);
        String body = stringBuilder.toString();

        android.content.Intent send = new android.content.Intent(android.content.Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(android.content.Intent.EXTRA_SUBJECT, subject);
        send.putExtra(android.content.Intent.EXTRA_TEXT, body);
        startActivity(android.content.Intent.createChooser(send, "Share Vacation"));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dbExec.shutdown();
    }

}
