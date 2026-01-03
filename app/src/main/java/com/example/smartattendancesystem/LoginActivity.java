package com.example.smartattendancesystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword, etStudentRoll, etClassName;
    private RadioGroup rgLoginType;
    private RadioButton rbTeacher, rbStudent;
    private LinearLayout llTeacherLogin, llStudentLogin;
    private Button btnLogin;
    private TextView tvSignupLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check if user is already logged in
        if (SharedPrefManager.getInstance(this).isLoggedIn()) {
            if (SharedPrefManager.getInstance(this).getUserType().equals("teacher")) {
                startActivity(new Intent(this, ClassesActivity.class));
            } else {
                startActivity(new Intent(this, StudentHomeActivity.class));
            }
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        rgLoginType = findViewById(R.id.rgLoginType);
        rbTeacher = findViewById(R.id.rbTeacher);
        rbStudent = findViewById(R.id.rbStudent);
        llTeacherLogin = findViewById(R.id.llTeacherLogin);
        llStudentLogin = findViewById(R.id.llStudentLogin);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etStudentRoll = findViewById(R.id.etStudentRoll);
        etClassName = findViewById(R.id.etClassNameLogin);

        btnLogin = findViewById(R.id.btnLogin);
        tvSignupLink = findViewById(R.id.tvSignupLink);

        rgLoginType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbTeacher) {
                llTeacherLogin.setVisibility(View.VISIBLE);
                llStudentLogin.setVisibility(View.GONE);
                tvSignupLink.setVisibility(View.VISIBLE);
            } else {
                llTeacherLogin.setVisibility(View.GONE);
                llStudentLogin.setVisibility(View.VISIBLE);
                tvSignupLink.setVisibility(View.GONE);
            }
        });

        btnLogin.setOnClickListener(v -> {
            if (rbTeacher.isChecked()) {
                loginTeacher();
            } else {
                loginStudent();
            }
        });

        tvSignupLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignupActivity.class));
        });
    }

    private void loginTeacher() {
        final String email = etEmail.getText().toString().trim();
        final String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.LOGIN_URL,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        if (jsonObject.getBoolean("success")) {
                            SharedPrefManager.getInstance(getApplicationContext()).teacherLogin(
                                    jsonObject.getInt("id"),
                                    jsonObject.getString("username"),
                                    jsonObject.getString("email")
                            );
                            startActivity(new Intent(LoginActivity.this, ClassesActivity.class));
                            finish();
                        } else {
                            Toast.makeText(LoginActivity.this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(LoginActivity.this, "Error parsing response", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(LoginActivity.this, "Network Error", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("email", email);
                params.put("password", password);
                return params;
            }
        };
        Volley.newRequestQueue(this).add(stringRequest);
    }

    private void loginStudent() {
        final String roll = etStudentRoll.getText().toString().trim();
        final String classNameStr = etClassName.getText().toString().trim();

        if (roll.isEmpty() || classNameStr.isEmpty()) {
            Toast.makeText(this, "Please enter Roll No and Class Name", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.STUDENT_LOGIN_URL,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        if (jsonObject.getBoolean("success")) {
                            SharedPrefManager.getInstance(getApplicationContext()).studentLogin(
                                    jsonObject.getInt("id"),
                                    jsonObject.getString("student_name"),
                                    jsonObject.getString("roll_no"),
                                    jsonObject.getInt("class_id"),
                                    jsonObject.getString("class_name")
                            );
                            startActivity(new Intent(LoginActivity.this, StudentHomeActivity.class));
                            finish();
                        } else {
                            Toast.makeText(LoginActivity.this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(LoginActivity.this, "Error parsing response: " + response, Toast.LENGTH_LONG).show();
                    }
                },
                error -> Toast.makeText(LoginActivity.this, "Network Error", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("roll_no", roll);
                params.put("class_name", classNameStr);
                return params;
            }
        };
        Volley.newRequestQueue(this).add(stringRequest);
    }
}
