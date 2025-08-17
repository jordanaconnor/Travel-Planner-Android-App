package com.example.capstone.database;

import android.app.Application;

import com.example.capstone.DAO.excursionDAO;
import com.example.capstone.DAO.vacationDAO;
import com.example.capstone.entities.excursions;
import com.example.capstone.entities.vacations;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Repository {
    private static final int NUMBER_OF_THREADS = 4;
    static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);
    private final excursionDAO mExcursionDAO;
    private final vacationDAO mVacationDAO;
    private List<vacations> mAllVacations;
    private List<excursions> mAllExcursions;
    private Integer mExcursionCountForVacation;
    private List<com.example.capstone.entities.excursions> mExcursionsForVacation;
    private com.example.capstone.entities.excursions mExcursionById;
    private com.example.capstone.entities.vacations mVacationById;

    public Repository(Application application) {
        com.example.capstone.database.AppDatabase db = com.example.capstone.database.AppDatabase.getDatabase(application);
        this.mExcursionDAO = db.excursionDAO();
        this.mVacationDAO = db.vacationDAO();
    }

    public List<vacations> searchVacationsByTitle(String q, String start, String end) {
        return this.mVacationDAO.searchByTitle(q, start, end);
    }

    public List<vacations> searchVacationsByExcursionTitle(String q, String start, String end) {
        return this.mVacationDAO.searchByExcursionTitle(q, start, end);
    }

    public List<vacations> searchByKeyword(String keyword) {
        return mVacationDAO.searchByKeyword(keyword);
    }

    public List<vacations> getAllVacations() {
        databaseWriteExecutor.execute(() -> {
            mAllVacations = mVacationDAO.getAllVacations();
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        return mAllVacations;
    }

    public void insert(vacations vacations) {
        databaseWriteExecutor.execute(() -> {
            mVacationDAO.insert(vacations);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void update(vacations vacations) {
        databaseWriteExecutor.execute(() -> {
            mVacationDAO.update(vacations);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void delete(vacations vacations) {
        databaseWriteExecutor.execute(() -> {
            mVacationDAO.delete(vacations);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public List<excursions> getAllExcursions() {
        databaseWriteExecutor.execute(() -> {
            mAllExcursions = mExcursionDAO.getAllExcursions();
        });

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return mAllExcursions;
    }

    public void insert(excursions excursions) {
        databaseWriteExecutor.execute(() -> {
            mExcursionDAO.insert(excursions);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void update(excursions excursions) {
        databaseWriteExecutor.execute(() -> {
            mExcursionDAO.update(excursions);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void delete(excursions excursions) {
        databaseWriteExecutor.execute(() -> {
            mExcursionDAO.delete(excursions);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public List<excursions> getExcursionsForVacation(int vacationId) {
        databaseWriteExecutor.execute(() ->
                mExcursionsForVacation = mExcursionDAO.getForVacation(vacationId));
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return mExcursionsForVacation;
    }


    public excursions getExcursionById(int id) {
        databaseWriteExecutor.execute(() ->
                mExcursionById = mExcursionDAO.getById(id));
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return mExcursionById;
    }

    public vacations getVacationById(int id) {
        databaseWriteExecutor.execute(() ->
                mVacationById = mVacationDAO.getById(id));
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return mVacationById;
    }

    public int countExcursionsForVacation(int vacationId) {
        databaseWriteExecutor.execute(() ->
                mExcursionCountForVacation = mExcursionDAO.countForVacation(vacationId));
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return Objects.requireNonNullElse(mExcursionCountForVacation, 0);
    }
}
