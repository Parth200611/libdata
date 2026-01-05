package com.mountreachsolution.librogo.ProfilFFragment;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.mountreachsolution.librogo.R;
import com.mountreachsolution.librogo.common.Urls;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class UpdateActity extends AppCompatActivity {
    String username;
    ProgressDialog progressDialog;
    MaterialToolbar toolbar;
    EditText etFullName, etMobile, etEmail, etAddress, etAadhar;
    AppCompatButton btnUpdate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_actity);

        // Toolbar
        toolbar = findViewById(R.id.toolbar);

        // EditTexts
        etFullName = findViewById(R.id.etFullName);
        etMobile = findViewById(R.id.etMobile);
        etEmail = findViewById(R.id.etEmail);
        etAddress = findViewById(R.id.etAddress);
        etAadhar = findViewById(R.id.etAadhar);

        // Button
        btnUpdate = findViewById(R.id.btnUpdate);
        btnUpdate.setOnClickListener(v -> validateAndUpdate());





        SharedPreferences sp = getSharedPreferences("studentSession", Context.MODE_PRIVATE);

        String name = sp.getString("name", "User");
        username = sp.getString("username", "Student");
        progressDialog = new ProgressDialog(UpdateActity.this);
        progressDialog.setMessage("Loading");
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.show();
        fetchStudentData(username);

    }
    private void validateAndUpdate() {

        String name = etFullName.getText().toString().trim();
        String mobile = etMobile.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String aadhar = etAadhar.getText().toString().trim();

        // Check empty fields
        if (name.isEmpty()) {
            Toast.makeText(this, "Full Name cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        if (mobile.isEmpty()) {
            Toast.makeText(this, "Mobile Number cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        if (email.isEmpty()) {
            Toast.makeText(this, "Email cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        if (address.isEmpty()) {
            Toast.makeText(this, "Address cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        if (aadhar.isEmpty()) {
            Toast.makeText(this, "Aadhar Number cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        // All valid — call update API
        updateStudentData();
    }
    private void updateStudentData() {

        ProgressDialog pd = new ProgressDialog(this);
        pd.setMessage("Updating...");
        pd.setCancelable(false);
        pd.show();

        StringRequest request = new StringRequest(Request.Method.POST, Urls.updateStu,
                response -> {
                    pd.dismiss();

                    try {
                        JSONObject obj = new JSONObject(response);

                        if (obj.getInt("success") == 1) {
                            Toast.makeText(UpdateActity.this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                            finish(); // go back
                        } else {
                            Toast.makeText(UpdateActity.this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        Toast.makeText(UpdateActity.this, "Parsing Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    pd.dismiss();
                    Toast.makeText(UpdateActity.this, "Volley Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();

                params.put("username", username);
                params.put("name", etFullName.getText().toString());
                params.put("mobile", etMobile.getText().toString());
                params.put("email", etEmail.getText().toString());
                params.put("address", etAddress.getText().toString());
                params.put("aadhar", etAadhar.getText().toString());

                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }



    public void fetchStudentData(String username) {



        StringRequest request = new StringRequest(Request.Method.POST, Urls.stuData,
                response -> {

                    try {
                        JSONObject obj = new JSONObject(response);

                        if (obj.getInt("success") == 1) {

                            JSONObject s = obj.getJSONObject("student");

                            // Fetch all fields
                            String id = s.getString("id");
                            String name = s.getString("name");
                            String number = s.getString("number");
                            String emailRes = s.getString("email");
                            String address = s.getString("address");
                            String adharno = s.getString("adharno");
                            String domain = s.getString("domain");
                            String roomtype = s.getString("roomtype");
                            String paymentmode = s.getString("paymentmode");
                            String usernameRes = s.getString("username");
                            String setNo = s.getString("setNo");
                            String date = s.getString("date");
                            String image = s.getString("image");

                            // Set data in EditText fields
                            etFullName.setText(name);
                            etMobile.setText(number);
                            etEmail.setText(emailRes);
                            etAddress.setText(address);
                            etAadhar.setText(adharno);

                            progressDialog.dismiss();







                        } else {
                            Toast.makeText(UpdateActity.this, "No data found.", Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }, error -> {
            Toast.makeText(UpdateActity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
        }) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("username", username);
                return params;
            }
        };

        Volley.newRequestQueue(UpdateActity.this).add(request);
    }
}