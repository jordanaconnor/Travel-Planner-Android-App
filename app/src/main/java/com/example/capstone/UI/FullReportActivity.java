package com.example.capstone.UI;

import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.capstone.R;
import com.example.capstone.database.Repository;
import com.example.capstone.entities.excursions;
import com.example.capstone.entities.vacations;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executors;

public class FullReportActivity extends AppCompatActivity {

    private Repository repo;
    private TextView tvGeneratedAt, tvReport;

    private static <T> List<T> safe(List<T> in) {
        return in == null ? new ArrayList<>() : in;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_full_report);

        repo = new Repository(getApplication());
        tvGeneratedAt = findViewById(R.id.tvGeneratedAt);
        tvReport = findViewById(R.id.tvReport);

        String ts = new SimpleDateFormat("MM/dd/yyyy hh:mm a", Locale.US).format(new Date());
        tvGeneratedAt.setText("Generated: " + ts);

        Executors.newSingleThreadExecutor().execute(() -> {
            List<vacations> allVac = safe(repoGetAllVacations());
            List<excursions> allEx = safe(repoGetAllExcursions());

            Collections.sort(allVac, Comparator.comparing(vacations::getStartDate, String::compareTo));

            Map<Integer, List<excursions>> exByVac = new HashMap<>();
            for (excursions e : allEx) {
                int vid = e.getVacationId();
                exByVac.computeIfAbsent(vid, k -> new ArrayList<>()).add(e);
            }

            for (List<excursions> list : exByVac.values()) {
                Collections.sort(list, Comparator.comparing(excursions::getExcursionDate, String::compareTo));
            }


            StringBuilder sb = new StringBuilder(1024);
            for (vacations v : allVac) {
                sb.append(v.getTitle())
                        .append(" — ")
                        .append(v.getStartDate())
                        .append(" to ")
                        .append(v.getEndDate())
                        .append("\n");

                List<excursions> exList = exByVac.get(v.getVacationsID());
                if (exList == null || exList.isEmpty()) {
                    sb.append("    (No excursions)\n");
                } else {
                    for (excursions e : exList) {
                        sb.append("    • ")
                                .append(e.getExcursionTitle())
                                .append(" — ")
                                .append(e.getExcursionDate())
                                .append("\n");
                    }
                }
                sb.append("\n");
            }

            String reportText = sb.toString();

            runOnUiThread(() -> {
                tvReport.setText(reportText);
            });
        });
    }

    private List<vacations> repoGetAllVacations() {
        return repo.getAllVacations();
    }

    private List<excursions> repoGetAllExcursions() {
        return repo.getAllExcursions();
    }
}
