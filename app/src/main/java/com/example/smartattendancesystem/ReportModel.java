package com.example.smartattendancesystem;

public class ReportModel {
    private String studentName;
    private String rollNo;
    private int presentCount;
    private int leaveCount;
    private double percentage;

    public ReportModel(String studentName, String rollNo, int presentCount, int leaveCount, double percentage) {
        this.studentName = studentName;
        this.rollNo = rollNo;
        this.presentCount = presentCount;
        this.leaveCount = leaveCount;
        this.percentage = percentage;
    }

    public String getStudentName() { return studentName; }
    public String getRollNo() { return rollNo; }
    public int getPresentCount() { return presentCount; }
    public int getLeaveCount() { return leaveCount; }
    public int getTotalAttended() { return presentCount + leaveCount; }
    public double getPercentage() { return percentage; }
}
