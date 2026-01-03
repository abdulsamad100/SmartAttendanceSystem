package com.example.smartattendancesystem;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MarkAttendanceActivity extends AppCompatActivity {

    private EditText etStudentName, etRollNo, etDate;
    private Spinner spStatus;
    private Button btnSave;
    private TextView tvTitle;
    private boolean isEdit = false;
    private int recordId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mark_attendance);

        tvTitle = findViewById(R.id.tvTitle);
        etStudentName = findViewById(R.id.etStudentName);
        etRollNo = findViewById(R.id.etRollNo);
        etDate = findViewById(R.id.etDate);
        spStatus = findViewById(R.id.spStatus);
        btnSave = findViewById(R.id.btnSave);

        // Set default date
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        etDate.setText(currentDate);

        // Check if editing
        if (getIntent().hasExtra("isEdit")) {
            isEdit = true;
            recordId = getIntent().getIntExtra("id", -1);
            tvTitle.setText("Edit Attendance");
            etStudentName.setText(getIntent().getStringExtra("name"));
            etRollNo.setText(getIntent().getStringExtra("roll"));
            etDate.setText(getIntent().getStringExtra("date"));
            
            String status = getIntent().getStringExtra("status");
            ArrayAdapter adapter = (ArrayAdapter) spStatus.getAdapter();
            if (adapter != null) {
                int position = adapter.getPosition(status);
                spStatus.setSelection(position);
            }
        }

        btnSave.setOnClickListener(v -> saveAttendance());
    }

    private void saveAttendance() {
        String name = etStudentName.getText().toString().trim();
        String roll = etRollNo.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String status = spStatus.getSelectedItem().toString();
        int teacherId = SharedPrefManager.getInstance(this).getTeacherId();

        if (name.isEmpty() || roll.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = isEdit ? Constants.UPDATE_ATTENDANCE_URL : Constants.ADD_ATTENDANCE_URL;

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    Toast.makeText(MarkAttendanceActivity.this, "Saved Successfully", Toast.LENGTH_SHORT).show();
                    finish();
                },
                error -> Toast.makeText(MarkAttendanceActivity.this, "Error saving", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                if (isEdit) {
                    params.put("id", String.valueOf(recordId));
                }
                params.put("teacher_id", String.valueOf(teacherId));
                params.put("student_name", name);
                params.put("roll_no", roll);
                params.put("status", status);
                params.put("date", date);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(stringRequest);
    }
}
