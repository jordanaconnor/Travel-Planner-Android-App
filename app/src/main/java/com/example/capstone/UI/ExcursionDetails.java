package com.example.capstone.UI;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import com.example.capstone.R;
import android.widget.Toast;
import com.example.capstone.database.Repository;
import com.example.capstone.entities.excursions;
import com.example.capstone.entities.vacations;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public class ExcursionDetails extends AppCompatActivity {
    private Repository repo;

    private int vacationId = -1;
    private int excursionId = -1;

    private EditText etTitle, etDate;
    private Button btnSave, btnDelete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_excursion_detail);

        repo = new Repository(getApplication());
        vacationId = getIntent().getIntExtra("vacationId", -1);
        excursionId = getIntent().getIntExtra("excursionId", -1);
        vacStart   = getIntent().getStringExtra("vacStart");
        vacEnd     = getIntent().getStringExtra("vacEnd");
        vacTitle   = getIntent().getStringExtra("vacTitle");

        etTitle = findViewById(R.id.etExcursionTitle);
        etDate  = findViewById(R.id.etExcursionDate);
        btnSave = findViewById(R.id.btnSaveExcursion);
        btnDelete = findViewById(R.id.btnDeleteExcursion);
        hookDatePicker(etDate);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        if (excursionId != -1) {
            excursions e = repo.getExcursionById(excursionId);
            if (e != null) {
                etTitle.setText(e.getExcursionTitle());
                etDate.setText(e.getExcursionDate());
            }
            btnDelete.setVisibility(View.VISIBLE);
        } else {
            btnDelete.setVisibility(View.GONE);
        }

        // delete
        btnDelete.setOnClickListener(v -> {
            excursions exc = repo.getExcursionById(excursionId);
            if (exc != null) {
                repo.delete(exc);
                Toast.makeText(this, "Excursion deleted", Toast.LENGTH_SHORT).show();
            }
            finish();
        });

        btnSave.setOnClickListener(v -> {
            if (vacationId == -1) {
                Toast.makeText(this, "Missing vacation context.", Toast.LENGTH_SHORT).show();
                return;
            }

            String title = etTitle.getText().toString().trim();
            String date = etDate.getText().toString().trim();

            if (title.isEmpty()) {
                Toast.makeText(this,"Title and Date required",Toast.LENGTH_SHORT).show();
                return;
            }
            if (date.isEmpty()) {
                Toast.makeText(this,"Title and Date required",Toast.LENGTH_SHORT).show();
                return;
            }
            if (!isValidDate(date)) {
                etDate.setError("Use MM/DD/YY");
                etDate.requestFocus();
                return;
            }
            if (vacStart != null && vacEnd != null && !isWithinVacation(date, vacStart, vacEnd)) {
                etDate.setError("Date must be between " + vacStart + " and " + vacEnd);
                etDate.requestFocus();
                return;
            }
            if (!isWithinVacation(date, vacStart, vacEnd)) return;

            if (excursionId == -1) {
                // create
                List<excursions> all = repo.getAllExcursions();
                int newId;

                if (all == null || all.size() == 0) {
                    newId = 1;
                } else {
                    excursions lastExcursion = all.get(all.size() - 1);
                    int lastId = lastExcursion.getExcursionsID();
                    newId = lastId + 1;
                }

                excursions exc = new excursions();
                exc.setExcursionsID(newId);
                exc.setVacationId(vacationId);
                exc.setExcursionTitle(title);
                exc.setExcursionDate(date);
                repo.insert(exc);

                excursionId = newId;
                Toast.makeText(this, "Excursion saved.", Toast.LENGTH_SHORT).show();
                btnDelete.setVisibility(View.VISIBLE);
            } else {
                // update
                excursions exc = repo.getExcursionById(excursionId);
                if (exc != null) {
                    exc.setExcursionTitle(title);
                    exc.setExcursionDate(date);
                    repo.update(exc);
                    Toast.makeText(this, "Excursion updated.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnDelete.setOnClickListener(v -> {
            if (excursionId != -1) {
                excursions exc = repo.getExcursionById(excursionId);
                if (exc != null) repo.delete(exc);
            }
            finish();
        });
    }

    private boolean isWithinVacation(String exDateText, String vacStart, String vacEnd) {
        vacations vacation = repo.getVacationById(vacationId);
        if (vacation == null) {
            Toast.makeText(this, "Vacation not found.", Toast.LENGTH_SHORT).show();
            return false;
        }

        try {
            Date exDate = dateFormat().parse(exDateText);
            Date start  = dateFormat().parse(vacation.getStartDate());
            Date end    = dateFormat().parse(vacation.getEndDate());

            if (exDate.before(start) || exDate.after(end)) {
                Toast.makeText(
                        this,
                        "Excursion date must be between " + vacation.getStartDate() + " and " + vacation.getEndDate(),
                        Toast.LENGTH_LONG
                ).show();
                return false;
            }
            return true;

        } catch (ParseException e) {
            Toast.makeText(this, "Invalid date.", Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    private static final String DATE_PATTERN = "MM/dd/yy";
    private String vacStart, vacEnd, vacTitle;
    private static java.text.SimpleDateFormat dateFormat() {
        SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_PATTERN, Locale.US);
        dateFormat.setLenient(false);
        Calendar pivot = Calendar.getInstance();
        pivot.set(2000, Calendar.JANUARY, 1);
        dateFormat.set2DigitYearStart(pivot.getTime());
        return dateFormat;
    }

    private Date parseStrict(String text) throws ParseException {
        return dateFormat().parse(text);
    }
    private boolean isValidDate(String text) {
        try {
            parseStrict(text);
            return true;
        }
        catch (ParseException ignore) {
            return false;
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        if (item.getItemId() == R.id.notifyExcursion) {
            String title = ((EditText)findViewById(R.id.etExcursionTitle)).getText().toString().trim();
            String date  = ((EditText)findViewById(R.id.etExcursionDate)).getText().toString().trim();
            scheduleExcursionAlert(date, title);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void requestExactAlarmPermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            android.app.AlarmManager alarmManager = (android.app.AlarmManager) getSystemService(android.content.Context.ALARM_SERVICE);
            if (alarmManager != null && !alarmManager.canScheduleExactAlarms()) {
                android.content.Intent i = new android.content.Intent(
                        android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                i.setData(android.net.Uri.parse("package:" + getPackageName()));
                startActivity(i);
            }
        }
    }
    private void scheduleExcursionAlert(String dateText, String title) {
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MM/dd/yy", Locale.US);
            simpleDateFormat.setLenient(false);
            Date date = simpleDateFormat.parse(dateText);
            long triggerAt = date.getTime();

            Intent intent = new Intent(this, com.example.capstone.UI.MyReceiver.class);
            intent.putExtra("key", "Excursion: " + title + " on " + dateText);

            int requestCode = ThreadLocalRandom.current().nextInt(0, 1000);

            PendingIntent alarmPendingIntent = PendingIntent.getBroadcast(
                    this,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_ONE_SHOT
            );

            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (alarmManager == null) return;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, alarmPendingIntent);
                } else {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, alarmPendingIntent);
                    Toast.makeText(this,
                            "Exact alarms not allowed. Enable “Alarms & reminders” in Settings.",
                            Toast.LENGTH_LONG).show();
                    requestExactAlarmPermission();
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, alarmPendingIntent);
            }

            Toast.makeText(this, "Excursion alert set", Toast.LENGTH_SHORT).show();
        } catch (ParseException e) {
            EditText et = findViewById(R.id.etExcursionDate);
            et.setError("Use MM/DD/YY");
            et.requestFocus();
        }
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
        getMenuInflater().inflate(R.menu.menu_excursion_details, menu);
        return true;
    }
}