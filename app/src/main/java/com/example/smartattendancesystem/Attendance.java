package com.example.smartattendancesystem;

public class Attendance {
    private int id;
    private String studentName;
    private String rollNo;
    private String status;
    private String date;

    public Attendance(int id, String studentName, String rollNo, String status, String date) {
        this.id = id;
        this.studentName = studentName;
        this.rollNo = rollNo;
        this.status = status;
        this.date = date;
    }

    public int getId() { return id; }
    public String getStudentName() { return studentName; }
    public String getRollNo() { return rollNo; }
    public String getStatus() { return status; }
    public String getDate() { return date; }
}
