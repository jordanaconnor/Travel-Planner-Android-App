package com.example.capstone.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;

import com.example.capstone.DAO.excursionDAO;
import com.example.capstone.DAO.userDAO;
import com.example.capstone.DAO.vacationDAO;
import com.example.capstone.entities.User;
import com.example.capstone.entities.excursions;
import com.example.capstone.entities.vacations;

@Database(entities = {vacations.class, excursions.class, User.class}, version = 13, exportSchema = false)
public abstract class AppDatabase extends androidx.room.RoomDatabase {
    private static volatile AppDatabase INSTANCE;

    static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "MyAppDatabase")
                            .fallbackToDestructiveMigration(true)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    public abstract vacationDAO vacationDAO();

    public abstract excursionDAO excursionDAO();

    public abstract userDAO userDAO();
}