package com.example.smartattendancesystem;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttendanceReportActivity extends AppCompatActivity {

    private int classId;
    private String className;
    private RecyclerView rvReport;
    private ReportAdapter adapter;
    private List<ReportModel> reportList;
    private TextView tvTotalConducted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_report);

        classId = getIntent().getIntExtra("class_id", -1);
        className = getIntent().getStringExtra("class_name");

        Toolbar toolbar = findViewById(R.id.toolbarReport);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Report: " + className);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvTotalConducted = findViewById(R.id.tvTotalConductedClasses);
        rvReport = findViewById(R.id.rvReport);
        rvReport.setLayoutManager(new LinearLayoutManager(this));
        reportList = new ArrayList<>();

        loadDetailedReport();
    }

    private void loadDetailedReport() {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.GET_DETAILED_REPORT_URL,
                response -> {
                    try {
                        JSONObject mainObj = new JSONObject(response);
                        int totalConducted = mainObj.getInt("total_conducted");
                        tvTotalConducted.setText("Total Conducted Classes: " + totalConducted);

                        JSONArray studentsArray = mainObj.getJSONArray("students");
                        reportList.clear();
                        for (int i = 0; i < studentsArray.length(); i++) {
                            JSONObject obj = studentsArray.getJSONObject(i);
                            
                            int present = obj.getInt("present");
                            int leave = obj.getInt("leave");
                            int attended = present + leave;
                            
                            double percentage = 0;
                            if (totalConducted > 0) {
                                percentage = (double) attended / totalConducted * 100;
                            }

                            reportList.add(new ReportModel(
                                    obj.getString("student_name"),
                                    obj.getString("roll_no"),
                                    present,
                                    leave,
                                    percentage
                            ));
                        }
                        adapter = new ReportAdapter(this, reportList);
                        rvReport.setAdapter(adapter);
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing report", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Network Error", Toast.LENGTH_SHORT).show()) {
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
