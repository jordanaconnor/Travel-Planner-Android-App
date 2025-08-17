package com.example.capstone.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "vacations")
public class vacations {
    @PrimaryKey(autoGenerate = true)
    public int vacationsID;

    public String title;
    public String notes;
    public String lodging;
    public double price;
    public String startDate;
    public String endDate;

    public vacations(int vacationsID, String title, String lodging, double price, String startDate, String endDate) {
        this.vacationsID = vacationsID;
        this.title = title;
        this.lodging = lodging;
        this.price = price;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public int getVacationsID() {

        return vacationsID;
    }

    //Encapsulation examples
    public void setVacationsID(int vacationsID) {
        this.vacationsID = vacationsID;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLodging() {
        return lodging;
    }

    public void setLodging(String lodging) {
        this.lodging = lodging;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}