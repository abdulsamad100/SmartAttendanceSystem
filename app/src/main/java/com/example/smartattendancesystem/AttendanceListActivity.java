package com.example.smartattendancesystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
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

public class AttendanceListActivity extends AppCompatActivity {

    private RecyclerView rvAttendance;
    private AttendanceAdapter adapter;
    private List<Attendance> attendanceList;
    private FloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_list);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Attendance Records");

        rvAttendance = findViewById(R.id.rvAttendance);
        rvAttendance.setLayoutManager(new LinearLayoutManager(this));
        attendanceList = new ArrayList<>();

        fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v -> {
            startActivity(new Intent(AttendanceListActivity.this, MarkAttendanceActivity.class));
        });

        loadAttendance();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAttendance();
    }

    private void loadAttendance() {
        int teacherId = SharedPrefManager.getInstance(this).getTeacherId();
        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.GET_ATTENDANCE_URL,
                response -> {
                    try {
                        attendanceList.clear();
                        JSONArray array = new JSONArray(response);
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            attendanceList.add(new Attendance(
                                    obj.getInt("id"),
                                    obj.getString("student_name"),
                                    obj.getString("roll_no"),
                                    obj.getString("status"),
                                    obj.getString("date")
                            ));
                        }
                        adapter = new AttendanceAdapter(this, attendanceList, new AttendanceAdapter.OnAttendanceActionListener() {
                            @Override
                            public void onEdit(Attendance attendance) {
                                Intent intent = new Intent(AttendanceListActivity.this, MarkAttendanceActivity.class);
                                intent.putExtra("isEdit", true);
                                intent.putExtra("id", attendance.getId());
                                intent.putExtra("name", attendance.getStudentName());
                                intent.putExtra("roll", attendance.getRollNo());
                                intent.putExtra("status", attendance.getStatus());
                                intent.putExtra("date", attendance.getDate());
                                startActivity(intent);
                            }

                            @Override
                            public void onDelete(Attendance attendance) {
                                confirmDelete(attendance.getId());
                            }
                        });
                        rvAttendance.setAdapter(adapter);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("teacher_id", String.valueOf(teacherId));
                return params;
            }
        };

        Volley.newRequestQueue(this).add(stringRequest);
    }

    private void confirmDelete(int id) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Yes", (dialog, which) -> deleteRecord(id))
                .setNegativeButton("No", null)
                .show();
    }

    private void deleteRecord(int id) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.DELETE_ATTENDANCE_URL,
                response -> {
                    Toast.makeText(this, "Deleted Successfully", Toast.LENGTH_SHORT).show();
                    loadAttendance();
                },
                error -> Toast.makeText(this, "Error deleting", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(id));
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
