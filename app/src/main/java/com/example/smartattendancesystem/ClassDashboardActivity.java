package com.example.smartattendancesystem;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class ClassDashboardActivity extends AppCompatActivity {

    private int classId, totalClasses;
    private String className;
    private TextView tvTotalStudents, tvRemainingClasses;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_class_dashboard);

        classId = getIntent().getIntExtra("class_id", -1);
        className = getIntent().getStringExtra("class_name");
        totalClasses = getIntent().getIntExtra("total_classes", 0);

        Toolbar toolbar = findViewById(R.id.toolbarDashboard);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(className);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvTotalStudents = findViewById(R.id.tvDashTotalStudents);
        tvRemainingClasses = findViewById(R.id.tvDashRemainingClasses);

        findViewById(R.id.cardStudentManagement).setOnClickListener(v -> {
            Intent intent = new Intent(this, StudentsActivity.class);
            intent.putExtra("class_id", classId);
            intent.putExtra("class_name", className);
            intent.putExtra("total_classes", totalClasses);
            startActivity(intent);
        });

        findViewById(R.id.cardMarkAttendance).setOnClickListener(v -> {
            Intent intent = new Intent(this, MarkDailyAttendanceActivity.class);
            intent.putExtra("class_id", classId);
            intent.putExtra("class_name", className);
            intent.putExtra("total_classes", totalClasses);
            startActivity(intent);
        });

        findViewById(R.id.cardAttendanceReport).setOnClickListener(v -> {
            Intent intent = new Intent(this, AttendanceReportActivity.class);
            intent.putExtra("class_id", classId);
            intent.putExtra("class_name", className);
            startActivity(intent);
        });

        fetchStats();
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchStats();
    }

    private void fetchStats() {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.BASE_URL + "get_class_dashboard_stats.php",
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        tvTotalStudents.setText(String.valueOf(obj.getInt("student_count")));
                        int conducted = obj.getInt("conducted_classes");
                        int remaining = totalClasses - conducted;
                        tvRemainingClasses.setText(String.valueOf(Math.max(0, remaining)));
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error fetching stats", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("class_id", String.valueOf(classId));
                return params;
            }
        };
        Volley.newRequestQueue(this).add(stringRequest);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
