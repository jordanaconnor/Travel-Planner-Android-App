package com.example.capstone.database;

import android.content.Context;

import androidx.room.Room;

public final class AppDatabaseSingleton {
    private static volatile AppDatabase INSTANCE;

    private AppDatabaseSingleton() {
    }

    public static AppDatabase get(Context ctx) {
        if (INSTANCE == null) {
            synchronized (AppDatabaseSingleton.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    ctx.getApplicationContext(),
                                    AppDatabase.class,
                                    "MyAppDatabase"
                            )
                            .fallbackToDestructiveMigration(true).build();
                }
            }
        }
        return INSTANCE;
    }
}
