package com.example.smartattendancesystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ProgressBar;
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

public class StudentHomeActivity extends AppCompatActivity {

    private TextView tvName, tvRoll, tvClassName, tvTotalConducted, tvPresent, tvAbsent, tvLeave, tvPercentage;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_home);

        Toolbar toolbar = findViewById(R.id.toolbarStudent);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Student Portal");
        }

        tvName = findViewById(R.id.tvStudentHomeName);
        tvRoll = findViewById(R.id.tvStudentHomeRoll);
        tvClassName = findViewById(R.id.tvStudentHomeClassName);
        tvTotalConducted = findViewById(R.id.tvStudentHomeTotalConducted);
        tvPresent = findViewById(R.id.tvStudentHomePresent);
        tvAbsent = findViewById(R.id.tvStudentHomeAbsent);
        tvLeave = findViewById(R.id.tvStudentHomeLeave);
        tvPercentage = findViewById(R.id.tvStudentHomePercentage);
        progressBar = findViewById(R.id.pbStudentHome);

        // Load local info from SharedPrefs
        tvName.setText(SharedPrefManager.getInstance(this).getStudentName());
        tvRoll.setText("ID: " + SharedPrefManager.getInstance(this).getStudentRoll());
        tvClassName.setText("Class: " + SharedPrefManager.getInstance(this).getClassName());

        fetchStudentStats();
    }

    private void fetchStudentStats() {
        int studentId = SharedPrefManager.getInstance(this).getStudentId();
        int classId = SharedPrefManager.getInstance(this).getClassId();

        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.GET_STUDENT_STATS_URL,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        int conducted = obj.getInt("total_conducted");
                        int present = obj.getInt("present");
                        int absent = obj.getInt("absent");
                        int leave = obj.getInt("leave");
                        
                        tvTotalConducted.setText("Total Conducted Classes: " + conducted);
                        tvPresent.setText(String.valueOf(present));
                        tvAbsent.setText(String.valueOf(absent));
                        tvLeave.setText(String.valueOf(leave));

                        int attended = present + leave;
                        double percentage = 0;
                        if (conducted > 0) {
                            percentage = (double) attended / conducted * 100;
                        }

                        tvPercentage.setText("Attendance Percentage: " + String.format("%.1f%%", percentage));
                        progressBar.setProgress((int) percentage);

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing stats", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Network Error", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("student_id", String.valueOf(studentId));
                params.put("class_id", String.valueOf(classId));
                return params;
            }
        };
        Volley.newRequestQueue(this).add(stringRequest);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            SharedPrefManager.getInstance(this).logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
