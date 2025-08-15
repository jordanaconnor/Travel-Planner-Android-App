package com.example.capstone.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "excursions")
public class excursions {

    @PrimaryKey(autoGenerate = true)

    private int excursionsID;
    public int vacationsID;
    public String excursionTitle;
    public String excursionDate;


    public int getExcursionsID() {
        return excursionsID;
    }

    public void setExcursionsID(int excursionsID) {
        this.excursionsID = excursionsID;
    }

    public int getVacationId() {
        return vacationsID;
    }
    public void setVacationId(int vacationId) {
        this.vacationsID = vacationId;
    }

    public String getExcursionTitle() {
        return excursionTitle;
    }
    public void setExcursionTitle(String excursionTitle) {
        this.excursionTitle = excursionTitle;
    }

    public String getExcursionDate() {
        return excursionDate;
    }
    public void setExcursionDate(String excursionDate) {
        this.excursionDate = excursionDate;
    }

    public excursions() {
        this.excursionsID = excursionsID;
        this.excursionTitle = excursionTitle;
        this.excursionDate = excursionDate;
    }


}
