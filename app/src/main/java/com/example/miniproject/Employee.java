package com.example.miniproject;

public class Employee {
    public String documentId;
    public String name;
    public String phno;
    public String age;
    public String employeeId;
    public String landId;
    public String workStatus = "Not available"; // Transient field

    public Employee() {} // No-argument constructor required for Firestore

    public Employee(String documentId, String name, String phno, String age, String employeeId, String landId) {
        this.documentId = documentId;
        this.name = name;
        this.phno = phno;
        this.age = age;
        this.employeeId = employeeId;
        this.landId = landId;
    }

    public void setWorkStatus(String workStatus) {
        this.workStatus = workStatus;
    }
}
