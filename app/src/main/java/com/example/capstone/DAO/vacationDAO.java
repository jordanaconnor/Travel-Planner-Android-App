package com.example.capstone.DAO;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.capstone.entities.excursions;
import com.example.capstone.entities.vacations;

import java.util.List;

@Dao
public interface vacationDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(vacations vacation);

    @Update
    void update(vacations vacation);

    @Delete
    void delete(vacations vacation);

    @Query("SELECT * FROM vacations ORDER BY vacationsID ASC")
    List<vacations> getAllVacations();

    @Query("SELECT * FROM vacations WHERE vacationsID = :id LIMIT 1")
    vacations getById(int id);

    @Query("SELECT * FROM vacations WHERE vacationsID =:vacationId ORDER BY vacationsID")
    List<vacations> getForVacation(int vacationId);


}
