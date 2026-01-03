package com.example.smartattendancesystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudentsActivity extends AppCompatActivity {

    private int classId, totalClasses;
    private String className;
    private RecyclerView rvStudents;
    private StudentAdapter adapter;
    private List<StudentModel> studentList;
    private Button btnGoToMarking, btnViewReport;
    private FloatingActionButton fabAddStudent;
    private TextView tvTotalStudents, tvRemainingClasses;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_students);

        classId = getIntent().getIntExtra("class_id", -1);
        className = getIntent().getStringExtra("class_name");
        totalClasses = getIntent().getIntExtra("total_classes", 0);

        Toolbar toolbar = findViewById(R.id.toolbarStudents);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(className + " Management");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvTotalStudents = findViewById(R.id.tvTotalStudents);
        tvRemainingClasses = findViewById(R.id.tvRemainingClasses);

        rvStudents = findViewById(R.id.rvStudents);
        rvStudents.setLayoutManager(new LinearLayoutManager(this));
        studentList = new ArrayList<>();

        fabAddStudent = findViewById(R.id.fabAddStudent);
        fabAddStudent.setOnClickListener(v -> showStudentDialog(null));

        btnGoToMarking = findViewById(R.id.btnGoToMarking);
        btnGoToMarking.setOnClickListener(v -> {
            if (studentList.isEmpty()) {
                Toast.makeText(this, "Add students first", Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent(this, MarkDailyAttendanceActivity.class);
                intent.putExtra("class_id", classId);
                intent.putExtra("class_name", className);
                intent.putExtra("total_classes", totalClasses);
                startActivity(intent);
            }
        });

        btnViewReport = findViewById(R.id.btnViewReport);
        btnViewReport.setOnClickListener(v -> {
            Intent intent = new Intent(this, AttendanceReportActivity.class);
            intent.putExtra("class_id", classId);
            intent.putExtra("class_name", className);
            startActivity(intent);
        });

        loadStudents();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStudents();
    }

    private void loadStudents() {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.GET_STUDENTS_URL,
                response -> {
                    try {
                        studentList.clear();
                        JSONArray array = new JSONArray(response);
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            studentList.add(new StudentModel(
                                    obj.getInt("id"),
                                    obj.getInt("class_id"),
                                    obj.getString("student_name"),
                                    obj.getString("roll_no")
                            ));
                        }
                        adapter = new StudentAdapter(this, studentList, new StudentAdapter.OnStudentActionListener() {
                            @Override
                            public void onEdit(StudentModel student) {
                                showStudentDialog(student);
                            }

                            @Override
                            public void onDelete(StudentModel student) {
                                deleteStudent(student.getId());
                            }
                        });
                        rvStudents.setAdapter(adapter);
                        
                        // Update UI stats
                        tvTotalStudents.setText(String.valueOf(studentList.size()));
                        fetchRemainingClasses();
                        
                    } catch (JSONException e) {
                        if (response.trim().equals("[]")) {
                             studentList.clear();
                             if(adapter != null) adapter.notifyDataSetChanged();
                             tvTotalStudents.setText("0");
                             tvRemainingClasses.setText(String.valueOf(totalClasses));
                        }
                    }
                },
                error -> Toast.makeText(this, "Error loading students", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("class_id", String.valueOf(classId));
                return params;
            }
        };
        Volley.newRequestQueue(this).add(stringRequest);
    }

    private void fetchRemainingClasses() {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.BASE_URL + "get_class_stats.php",
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        int conducted = obj.getInt("conducted_classes");
                        int remaining = totalClasses - conducted;
                        tvRemainingClasses.setText(String.valueOf(Math.max(0, remaining)));
                    } catch (JSONException e) {
                        tvRemainingClasses.setText(String.valueOf(totalClasses));
                    }
                },
                error -> tvRemainingClasses.setText(String.valueOf(totalClasses))) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("class_id", String.valueOf(classId));
                return params;
            }
        };
        Volley.newRequestQueue(this).add(stringRequest);
    }

    private void showStudentDialog(StudentModel student) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_student, null);
        EditText etName = view.findViewById(R.id.etDialogStudentName);
        EditText etRoll = view.findViewById(R.id.etDialogRollNo);

        if (student != null) {
            etName.setText(student.getStudentName());
            etRoll.setText(student.getRollNo());
        }

        builder.setView(view)
                .setTitle(student == null ? "Add Student" : "Edit Student")
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String roll = etRoll.getText().toString().trim();
                    if (!name.isEmpty() && !roll.isEmpty()) {
                        saveStudent(name, roll, student == null ? -1 : student.getId());
                    }
                })
                .setNegativeButton("Cancel", null).show();
    }

    private void saveStudent(String name, String roll, int id) {
        String url = (id == -1) ? Constants.ADD_STUDENT_URL : Constants.UPDATE_STUDENT_URL;
        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> loadStudents(),
                error -> Toast.makeText(this, "Error saving student", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                if (id != -1) params.put("id", String.valueOf(id));
                params.put("student_name", name);
                params.put("roll_no", roll);
                params.put("class_id", String.valueOf(classId));
                params.put("class_name", className); // SENDING CLASS NAME TO SERVER
                return params;
            }
        };
        Volley.newRequestQueue(this).add(stringRequest);
    }

    private void deleteStudent(int id) {
        StringRequest sr = new StringRequest(Request.Method.POST, Constants.DELETE_STUDENT_URL,
                response -> loadStudents(),
                error -> Toast.makeText(this, "Error deleting student", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(id));
                return params;
            }
        };
        Volley.newRequestQueue(this).add(sr);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
