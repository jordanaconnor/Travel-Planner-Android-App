package com.example.capstone.DAO;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.capstone.entities.excursions;

import java.util.List;

@Dao
public interface excursionDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(excursions excursion);

    @Update
    void update(excursions excursion);

    @Delete
    void delete(excursions excursion);

    @Query("SELECT * FROM excursions ORDER BY excursionsID ASC")
    List<excursions> getAllExcursions();

    @Query("SELECT * FROM excursions WHERE excursionsID=:id LIMIT 1")
    excursions getById(int id);

    @Query("SELECT * FROM excursions WHERE vacationsID=:vacationsID ORDER BY excursionsID ASC")
    List<excursions> getForVacation(int vacationsID);

    @Query("SELECT COUNT(*) FROM excursions WHERE vacationsID=:vacationsID")
    int countForVacation(int vacationsID);

}