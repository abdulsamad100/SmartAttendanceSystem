package com.example.smartattendancesystem;

public class ClassModel {
    private int id;
    private String className;
    private int totalClasses;
    private int studentCount;
    private int conductedCount;

    public ClassModel(int id, String className, int totalClasses, int studentCount, int conductedCount) {
        this.id = id;
        this.className = className;
        this.totalClasses = totalClasses;
        this.studentCount = studentCount;
        this.conductedCount = conductedCount;
    }

    public int getId() { return id; }
    public String getClassName() { return className; }
    public int getTotalClasses() { return totalClasses; }
    public int getStudentCount() { return studentCount; }
    public int getConductedCount() { return conductedCount; }
    public int getRemainingClasses() { return Math.max(0, totalClasses - conductedCount); }
}
