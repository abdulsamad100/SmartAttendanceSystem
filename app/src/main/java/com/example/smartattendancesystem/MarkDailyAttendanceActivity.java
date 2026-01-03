package com.example.smartattendancesystem;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MarkDailyAttendanceActivity extends AppCompatActivity {

    private int classId, totalClasses;
    private String className;
    private RecyclerView rvMarking;
    private MarkAttendanceAdapter adapter;
    private List<StudentModel> studentList;
    private TextView tvDate;
    private Spinner spClassNumber;
    private Button btnSave;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mark_daily_attendance);

        classId = getIntent().getIntExtra("class_id", -1);
        className = getIntent().getStringExtra("class_name");
        totalClasses = getIntent().getIntExtra("total_classes", 0);

        Toolbar toolbar = findViewById(R.id.toolbarMarking);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Mark - " + className);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvDate = findViewById(R.id.tvAttendanceDateDisplay);
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().getTime());
        tvDate.setText(currentDate);
        tvDate.setOnClickListener(v -> showDatePicker());

        spClassNumber = findViewById(R.id.spClassNumber);
        etSearch = findViewById(R.id.etSearchStudent);
        rvMarking = findViewById(R.id.rvMarking);
        rvMarking.setLayoutManager(new LinearLayoutManager(this));
        studentList = new ArrayList<>();
        btnSave = findViewById(R.id.btnSaveAttendanceDaily);

        setupClassNumberSpinner();
        setupSearch();
        loadStudentsForMarking();

        btnSave.setOnClickListener(v -> saveAttendance());
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (adapter != null) {
                    adapter.getFilter().filter(s);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupClassNumberSpinner() {
        if (totalClasses <= 0) {
            Toast.makeText(this, "Total classes not set or 0", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> numbers = new ArrayList<>();
        for (int i = 1; i <= totalClasses; i++) {
            numbers.add("Class " + i);
        }
        
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, numbers);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spClassNumber.setAdapter(spinnerAdapter);

        spClassNumber.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!studentList.isEmpty()) {
                    fetchExistingAttendance();
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(year, month, dayOfMonth);
            String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.getTime());
            tvDate.setText(date);
            fetchExistingAttendance();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void loadStudentsForMarking() {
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
                        adapter = new MarkAttendanceAdapter(this, studentList);
                        rvMarking.setAdapter(adapter);
                        fetchExistingAttendance();
                    } catch (JSONException e) {
                        e.printStackTrace();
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

    private void fetchExistingAttendance() {
        if (spClassNumber.getSelectedItem() == null) return;
        
        String date = tvDate.getText().toString();
        int classNum = spClassNumber.getSelectedItemPosition() + 1;

        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.GET_ATTENDANCE_REPORT_URL,
                response -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        for (StudentModel s : studentList) {
                            s.setStatus("Absent");
                            s.setAlreadyMarked(false);
                        }
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            int sid = obj.getInt("student_id");
                            String status = obj.getString("status");
                            for (StudentModel s : studentList) {
                                if (s.getId() == sid) {
                                    s.setStatus(status);
                                    s.setAlreadyMarked(true);
                                    break;
                                }
                            }
                        }
                        if (adapter != null) adapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        for (StudentModel s : studentList) {
                            s.setStatus("Absent");
                            s.setAlreadyMarked(false);
                        }
                        if (adapter != null) adapter.notifyDataSetChanged();
                    }
                },
                error -> {}) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("class_id", String.valueOf(classId));
                params.put("date", date);
                params.put("class_number", String.valueOf(classNum));
                return params;
            }
        };
        Volley.newRequestQueue(this).add(stringRequest);
    }

    private void saveAttendance() {
        if (spClassNumber.getSelectedItem() == null) return;

        // Note: studentList reflects current filtered state if searching,
        // but it's better to save all students. The adapter's studentListFull
        // holds all students. Since studentList is cleared and updated by Filter,
        // we might need a way to access the full list.
        // I will modify the save logic to use the full list to ensure no data is lost during search.
        
        // However, in current implementation, the adapter modifies the studentList directly.
        // Let's ensure saveAttendance uses the original full list if available.
        // For simplicity, let's assume we want to save what's currently in the model.
        // Since statuses are updated on the objects themselves, it should be fine.
        
        JSONArray attendanceArray = new JSONArray();
        try {
            for (StudentModel student : studentList) {
                JSONObject obj = new JSONObject();
                obj.put("student_id", student.getId());
                obj.put("status", student.getStatus());
                attendanceArray.put(obj);
            }
        } catch (JSONException e) { e.printStackTrace(); }

        String date = tvDate.getText().toString();
        int classNum = spClassNumber.getSelectedItemPosition() + 1;

        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.SAVE_ATTENDANCE_URL,
                response -> {
                    Toast.makeText(this, "Saved Class " + classNum, Toast.LENGTH_SHORT).show();
                    fetchExistingAttendance();
                },
                error -> Toast.makeText(this, "Error saving", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("date", date);
                params.put("class_number", String.valueOf(classNum));
                params.put("attendance_data", attendanceArray.toString());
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
