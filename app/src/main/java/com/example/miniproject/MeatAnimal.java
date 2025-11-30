package com.example.miniproject;

import java.util.Date;

public class MeatAnimal {
    public String documentId;
    public String type;
    public String name;
    public Date birthDate;
    public Date expectedReadyDate;
    public boolean isReady;

    public MeatAnimal() {
        // Default constructor required for calls to DataSnapshot.getValue(MeatAnimal.class)
    }

    public MeatAnimal(String type, String name, Date birthDate, Date expectedReadyDate) {
        this.type = type;
        this.name = name;
        this.birthDate = birthDate;
        this.expectedReadyDate = expectedReadyDate;
        this.isReady = false;
    }

    // Check if the meat animal is ready for meat
    public boolean isReadyForMeat() {
        return expectedReadyDate != null && new Date().after(expectedReadyDate);
    }
}
