package com.example.smartattendancesystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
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

public class ClassesActivity extends AppCompatActivity {

    private RecyclerView rvClasses;
    private ClassAdapter adapter;
    private List<ClassModel> classList;
    private FloatingActionButton fabAddClass;
    private TextView tvHelloTeacher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_classes);

        Toolbar toolbar = findViewById(R.id.toolbarClasses);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("My Classes");
        }

        tvHelloTeacher = findViewById(R.id.tvHelloTeacher);
        String teacherName = SharedPrefManager.getInstance(this).getTeacherName();
        tvHelloTeacher.setText("Hello, " + teacherName);

        rvClasses = findViewById(R.id.rvClasses);
        rvClasses.setLayoutManager(new LinearLayoutManager(this));
        classList = new ArrayList<>();

        fabAddClass = findViewById(R.id.fabAddClass);
        fabAddClass.setOnClickListener(v -> showClassDialog(null));

        loadClasses();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadClasses();
    }

    private void loadClasses() {
        int teacherId = SharedPrefManager.getInstance(this).getTeacherId();
        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.GET_CLASSES_URL,
                response -> {
                    try {
                        classList.clear();
                        JSONArray array = new JSONArray(response);
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            classList.add(new ClassModel(
                                    obj.getInt("id"), 
                                    obj.getString("class_name"),
                                    obj.getInt("total_classes"),
                                    obj.optInt("student_count", 0),
                                    obj.optInt("conducted_count", 0)
                            ));
                        }
                        adapter = new ClassAdapter(this, classList, new ClassAdapter.OnClassActionListener() {
                            @Override
                            public void onOpenDashboard(ClassModel classModel) {
                                Intent intent = new Intent(ClassesActivity.this, ClassDashboardActivity.class);
                                intent.putExtra("class_id", classModel.getId());
                                intent.putExtra("class_name", classModel.getClassName());
                                intent.putExtra("total_classes", classModel.getTotalClasses());
                                startActivity(intent);
                            }

                            @Override
                            public void onEdit(ClassModel classModel) {
                                showClassDialog(classModel);
                            }

                            @Override
                            public void onDelete(ClassModel classModel) {
                                confirmDeleteClass(classModel.getId());
                            }
                        });
                        rvClasses.setAdapter(adapter);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error loading classes", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("teacher_id", String.valueOf(teacherId));
                return params;
            }
        };
        Volley.newRequestQueue(this).add(stringRequest);
    }

    private void showClassDialog(ClassModel classModel) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_class, null);
        EditText etName = view.findViewById(R.id.etDialogClassName);
        EditText etTotal = view.findViewById(R.id.etDialogTotalClasses);

        if (classModel != null) {
            etName.setText(classModel.getClassName());
            etTotal.setText(String.valueOf(classModel.getTotalClasses()));
        }

        builder.setView(view)
                .setTitle(classModel == null ? "Add Class" : "Edit Class")
                .setPositiveButton("Save", (dialog, which) -> {
                    String className = etName.getText().toString().trim();
                    String totalStr = etTotal.getText().toString().trim();
                    if (!className.isEmpty() && !totalStr.isEmpty()) {
                        saveClass(className, Integer.parseInt(totalStr), classModel == null ? -1 : classModel.getId());
                    }
                })
                .setNegativeButton("Cancel", null).show();
    }

    private void saveClass(String className, int totalClasses, int id) {
        String url = (id == -1) ? Constants.ADD_CLASS_URL : Constants.UPDATE_CLASS_URL;
        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> loadClasses(),
                error -> Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                if (id != -1) params.put("id", String.valueOf(id));
                params.put("class_name", className);
                params.put("total_classes", String.valueOf(totalClasses));
                params.put("teacher_id", String.valueOf(SharedPrefManager.getInstance(ClassesActivity.this).getTeacherId()));
                return params;
            }
        };
        Volley.newRequestQueue(this).add(stringRequest);
    }

    private void confirmDeleteClass(int id) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Class")
                .setMessage("Delete class and all associated data?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    StringRequest sr = new StringRequest(Request.Method.POST, Constants.DELETE_CLASS_URL,
                            response -> loadClasses(),
                            error -> Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show()) {
                        @Override
                        protected Map<String, String> getParams() {
                            Map<String, String> params = new HashMap<>();
                            params.put("id", String.valueOf(id));
                            return params;
                        }
                    };
                    Volley.newRequestQueue(this).add(sr);
                })
                .setNegativeButton("No", null).show();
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
