package com.example.smartattendancesystem;

public class StudentModel {
    private int id;
    private int classId;
    private String studentName;
    private String rollNo;
    private String status; 
    private boolean isAlreadyMarked; // New field to track if attendance was already saved for this student

    public StudentModel(int id, int classId, String studentName, String rollNo) {
        this.id = id;
        this.classId = classId;
        this.studentName = studentName;
        this.rollNo = rollNo;
        this.status = "Absent"; 
        this.isAlreadyMarked = false;
    }

    public int getId() { return id; }
    public int getClassId() { return classId; }
    public String getStudentName() { return studentName; }
    public String getRollNo() { return rollNo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public boolean isAlreadyMarked() { return isAlreadyMarked; }
    public void setAlreadyMarked(boolean alreadyMarked) { isAlreadyMarked = alreadyMarked; }
}
