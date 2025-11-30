package com.example.miniproject;

import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class Cow {
    public String documentId;
    public String name;
    public String gender;
    public Date birthDate;
    public boolean isPregnant;
    public Date lastBredDate;
    public Date expectedDueDate;
    public Date lastCalvingDate;
    public Date expectedEndOfLactationDate;

    public Cow() {
        // Default constructor required for calls to DataSnapshot.getValue(Cow.class)
    }

    public Cow(String name, Date birthDate) {
        this.name = name;
        this.birthDate = birthDate;
        this.isPregnant = false;
    }

    public Cow(String name, String gender, Date birthDate) {
        this.name = name;
        this.gender = gender;
        this.birthDate = birthDate;
        this.isPregnant = false;
    }

    // Call this method after setting lastBredDate
    public void calculateExpectedDueDate() {
        if (lastBredDate != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(lastBredDate);
            calendar.add(Calendar.DAY_OF_YEAR, 283); // Gestation period is approx 283 days
            this.expectedDueDate = calendar.getTime();
        }
    }

    // Call this method after setting lastCalvingDate
    public void calculateExpectedEndOfLactationDate() {
        if (lastCalvingDate != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(lastCalvingDate);
            calendar.add(Calendar.MONTH, 10); // Lactation period is approx 10 months
            this.expectedEndOfLactationDate = calendar.getTime();
        }
    }

    // Check if the cow is ready for breeding (15 months old and not pregnant)
    public boolean isReadyForBreeding() {
        if (birthDate == null) {
            return false;
        }
        Calendar breedingReadyCal = Calendar.getInstance();
        breedingReadyCal.setTime(birthDate);
        breedingReadyCal.add(Calendar.MONTH, 15); // Breeding age approx 15 months

        return new Date().after(breedingReadyCal.getTime()) && !isPregnant;
    }

    // Check if the cow is due for milk based on lactation end date
    public boolean isDueForMilk() {
        return expectedEndOfLactationDate != null && new Date().before(expectedEndOfLactationDate);
    }
}
