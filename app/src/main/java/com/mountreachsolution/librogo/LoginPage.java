package com.mountreachsolution.librogo;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.mountreachsolution.librogo.common.Urls;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class LoginPage extends AppCompatActivity {
    EditText emailInput, passwordInput;
    CheckBox rememberMe;
    AppCompatButton loginButton;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_page);
        // Initialize views
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        rememberMe = findViewById(R.id.rememberMe);
        loginButton = findViewById(R.id.loginButton);

        // Login button click
        loginButton.setOnClickListener(v -> validateAndLogin());

    }
    private void validateAndLogin() {

        String username = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        // Validate username
        if (username.isEmpty()) {
            emailInput.setError("Enter username");
            emailInput.requestFocus();
            return;
        }

        // Validate password
        if (password.isEmpty()) {
            passwordInput.setError("Enter password");
            passwordInput.requestFocus();
            return;
        }

        // All validation passed
        loginStudent(username, password);
    }

    private void loginStudent(String username, String password) {



        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Logging in...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        StringRequest request = new StringRequest(Request.Method.POST, Urls.loginStudent,
                response -> {
                    progressDialog.dismiss();

                    try {
                        JSONObject json = new JSONObject(response);

                        int success = json.getInt("success");

                        if (success == 1) {

                            JSONObject student = json.getJSONObject("student");

                            // Extract all student fields
                            String id = student.getString("id");
                            String name = student.getString("name");
                            String number = student.getString("number");
                            String email = student.getString("email");
                            String address = student.getString("address");
                            String adharno = student.getString("adharno");
                            String domain = student.getString("domain");
                            String roomtype = student.getString("roomtype");
                            String paymentmode = student.getString("paymentmode");
                            String username1 = student.getString("username");
                            String setNo = student.getString("setNo");
                            String date = student.getString("date");

                            Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();

                            // Save in SharedPreferences
                            SharedPreferences sp = getSharedPreferences("studentSession", MODE_PRIVATE);
                            SharedPreferences.Editor editor = sp.edit();

                            editor.putString("id", id);
                            editor.putString("name", name);
                            editor.putString("number", number);
                            editor.putString("email", email);
                            editor.putString("address", address);
                            editor.putString("adharno", adharno);
                            editor.putString("domain", domain);
                            editor.putString("roomtype", roomtype);
                            editor.putString("paymentmode", paymentmode);
                            editor.putString("username", username1);
                            editor.putString("setNo", setNo);
                            editor.putString("date", date);
                            editor.putString("isLogin", "true");

                            editor.apply();

                            // Move to Dashboard Activity
                            Intent intent = new Intent(this, HomePage.class);
                            startActivity(intent);
                            finish();

                        } else {
                            Toast.makeText(this, json.getString("message"), Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Parsing error!", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Network error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("username", username);
                params.put("password", password);
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }

}