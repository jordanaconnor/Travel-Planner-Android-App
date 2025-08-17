package com.example.capstone.UI;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.capstone.R;
import com.example.capstone.database.Repository;
import com.example.capstone.entities.excursions;
import com.example.capstone.entities.vacations;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SearchResultsActivity extends AppCompatActivity {

    private EditText etKeyword;
    private Button btnSearch, btnClear;
    private TextView tvEmpty;
    private RecyclerView rvResults;
    private VacationAdapter adapter;
    private Repository repo;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_results);

        repo = new Repository(getApplication());

        etKeyword = findViewById(R.id.etKeyword);
        btnSearch = findViewById(R.id.btnSearch);
        btnClear = findViewById(R.id.btnClear);
        tvEmpty = findViewById(R.id.tvEmpty);
        rvResults = findViewById(R.id.rvResults);

        rvResults.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VacationAdapter(this);
        adapter.setVacations(new ArrayList<>());
        rvResults.setAdapter(adapter);

        etKeyword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                runSearch();
                return true;
            }
            return false;
        });

        btnSearch.setOnClickListener(v -> runSearch());


        btnClear.setOnClickListener(v -> {
            etKeyword.setText("");
            adapter.setVacations(new ArrayList<>());
            tvEmpty.setVisibility(View.VISIBLE);
        });

        toggleEmpty(true);
    }

    private void toggleEmpty(boolean showEmpty) {
        tvEmpty.setVisibility(showEmpty ? View.VISIBLE : View.GONE);
        rvResults.setVisibility(showEmpty ? View.GONE : View.VISIBLE);
    }

    private void runSearch() {
        String kw = etKeyword.getText().toString().trim().toLowerCase(Locale.US);

        List<vacations> vacations = getRepository().getAllVacations();
        List<excursions> excursions = getRepository().getAllExcursions();
        android.util.Log.d("SRCH", "vacations=" + (vacations == null ? 0 : vacations.size()) +
                " excursions=" + (excursions == null ? 0 : excursions.size()));

        Map<Integer, List<excursions>> exByVac = new HashMap<>();
        for (excursions ex : excursions) {
            exByVac.computeIfAbsent(ex.getVacationId(), k -> new ArrayList<>()).add(ex);
        }

        List<vacations> out = new ArrayList<>();
        for (vacations v : vacations) {
            boolean ok = true;

            if (!kw.isEmpty()) {
                String vacText = (safe(v.getTitle()) + " " + safe(v.getNotes()) + " " + safe(v.getLodging()))
                        .toLowerCase(Locale.US);
                boolean hit = vacText.contains(kw);

                if (!hit) {
                    List<excursions> list = exByVac.getOrDefault(v.getVacationsID(), Collections.emptyList());
                    for (excursions ex : list) {
                        if (safe(ex.getExcursionTitle()).toLowerCase(Locale.US).contains(kw)) {
                            hit = true;
                            break;
                        }
                    }
                }
                ok &= hit;
                if (!ok) continue;
            }

            if (ok) out.add(v);
        }

        adapter.setVacations(out);
        toggleEmpty(out.isEmpty());
        hideKeyboard();
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private void hideKeyboard() {
        View v = getCurrentFocus();
        if (v != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
        }
    }

    private Repository getRepository() {
        if (repo == null) repo = new Repository(getApplication());
        return repo;
    }
}

