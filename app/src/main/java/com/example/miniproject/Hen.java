package com.example.miniproject;

import java.util.Calendar;
import java.util.Date;

public class Hen {
    public String documentId;
    public String name;
    public Date birthDate;
    public boolean isMature;
    public Date startOfLayingDate;
    public boolean isHatching;
    public Date hatchingStartDate;
    public Date expectedHatchDate;

    public Hen() {
        // Default constructor required for calls to DataSnapshot.getValue(Hen.class)
    }

    public Hen(String name, Date birthDate) {
        this.name = name;
        this.birthDate = birthDate;
        this.isMature = false;
        this.isHatching = false;
    }

    // Call this method after setting birthDate
    public void calculateStartOfLayingDate() {
        if (birthDate != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(birthDate);
            calendar.add(Calendar.WEEK_OF_YEAR, 20); // Maturity period is approx 20 weeks
            this.startOfLayingDate = calendar.getTime();
            this.isMature = new Date().after(this.startOfLayingDate);
        }
    }

    // Call this method after setting hatchingStartDate
    public void calculateExpectedHatchDate() {
        if (hatchingStartDate != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(hatchingStartDate);
            calendar.add(Calendar.DAY_OF_YEAR, 21); // Incubation period is approx 21 days
            this.expectedHatchDate = calendar.getTime();
        }
    }

    // Check if the hen is mature and ready to lay eggs
    public boolean isReadyToLayEggs() {
        return isMature && !isHatching; // If mature and not currently hatching
    }
}
