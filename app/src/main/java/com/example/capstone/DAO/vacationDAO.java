package com.example.capstone.DAO;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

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

    @Query("SELECT * FROM vacations " +
            "WHERE (:q IS NULL OR :q = '' OR title LIKE '%' || :q || '%') " +
            "AND (:start IS NULL OR startDate >= :start) " +
            "AND (:end   IS NULL OR endDate   <= :end) " +
            "ORDER BY startDate ASC")
    List<vacations> searchByTitle(String q, String start, String end);

    @Query("SELECT DISTINCT v.* FROM vacations v " +
            "INNER JOIN excursions e ON e.vacationsID = v.vacationsID " +
            "WHERE (:q IS NULL OR :q = '' OR e.excursionTitle LIKE '%' || :q || '%') " +
            "AND (:start IS NULL OR v.startDate >= :start) " +
            "AND (:end   IS NULL OR v.endDate   <= :end) " +
            "ORDER BY v.startDate ASC")
    List<vacations> searchByExcursionTitle(String q, String start, String end);

    @Query("SELECT * FROM vacations WHERE title LIKE '%' || :keyword || '%'")
    List<vacations> searchByKeyword(String keyword);
}
