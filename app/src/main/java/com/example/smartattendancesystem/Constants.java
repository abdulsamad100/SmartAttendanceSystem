package com.example.smartattendancesystem;

public class Constants {
    // Replace with your XAMPP server IP address
    public static final String BASE_URL = "http://10.0.2.2/attendance_app/";
    
    public static final String SIGNUP_URL = BASE_URL + "signup.php";
    public static final String LOGIN_URL = BASE_URL + "login.php";
    public static final String STUDENT_LOGIN_URL = BASE_URL + "student_login.php";

    // Class Endpoints
    public static final String ADD_CLASS_URL = BASE_URL + "add_class.php";
    public static final String GET_CLASSES_URL = BASE_URL + "get_classes.php";
    public static final String UPDATE_CLASS_URL = BASE_URL + "update_class.php";
    public static final String DELETE_CLASS_URL = BASE_URL + "delete_class.php";

    // Student Endpoints
    public static final String ADD_STUDENT_URL = BASE_URL + "add_student.php";
    public static final String GET_STUDENTS_URL = BASE_URL + "get_students.php";
    public static final String UPDATE_STUDENT_URL = BASE_URL + "update_student.php";
    public static final String DELETE_STUDENT_URL = BASE_URL + "delete_student.php";

    // Attendance Endpoints
    public static final String SAVE_ATTENDANCE_URL = BASE_URL + "save_attendance.php";
    public static final String GET_ATTENDANCE_REPORT_URL = BASE_URL + "get_attendance_report.php";
    public static final String GET_DETAILED_REPORT_URL = BASE_URL + "get_detailed_report.php";
    public static final String GET_STUDENT_STATS_URL = BASE_URL + "get_student_stats.php";
    
    // Legacy Endpoints
    public static final String GET_ATTENDANCE_URL = GET_ATTENDANCE_REPORT_URL;
    public static final String DELETE_ATTENDANCE_URL = BASE_URL + "delete_attendance.php";
    public static final String UPDATE_ATTENDANCE_URL = BASE_URL + "update_attendance.php";
    public static final String ADD_ATTENDANCE_URL = BASE_URL + "add_attendance.php";
}
