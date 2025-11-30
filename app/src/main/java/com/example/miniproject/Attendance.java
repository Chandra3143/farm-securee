package com.example.miniproject;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

public class Attendance {
    private String employeeId;
    @ServerTimestamp
    private Date date;
    private String status;
    private String workStatus;

    public Attendance() {
        // Required for Firestore
    }

    public Attendance(String employeeId, String status, String workStatus) {
        this.employeeId = employeeId;
        this.status = status;
        this.workStatus = workStatus;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public Date getDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }

    public String getWorkStatus() {
        return workStatus;
    }

    public void setWorkStatus(String workStatus) {
        this.workStatus = workStatus;
    }
}
