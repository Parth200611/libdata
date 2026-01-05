package com.mountreachsolution.librogo.ProfilFFragment;

import static java.security.AccessController.getContext;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.mountreachsolution.librogo.R;
import com.mountreachsolution.librogo.common.Urls;
import com.mountreachsolution.librogo.common.VolleyMultipartRequest;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class EditProfil extends AppCompatActivity {

    ImageView ivBack, getImage;
    TextView userName, userEmail, passwordError;
    EditText email, phoneNumber, password;

    String username;
    ProgressDialog progressDialog;

    CircleImageView profileImage;

    Bitmap bitmap;
    Uri filepath;
    private int pick_image_request = 789;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profil);
        ivBack = findViewById(R.id.ivBack);
        profileImage = findViewById(R.id.profileImage);
        getImage = findViewById(R.id.getImage);

        userName = findViewById(R.id.userName);
        userEmail = findViewById(R.id.userEmail);

        email = findViewById(R.id.email);
        phoneNumber = findViewById(R.id.PhoneNumber);
        password = findViewById(R.id.password);

        passwordError = findViewById(R.id.passwordError);

        SharedPreferences sp = getSharedPreferences("studentSession", Context.MODE_PRIVATE);

        String name = sp.getString("name", "User");
         username = sp.getString("username", "Student");
        progressDialog = new ProgressDialog(EditProfil.this);
        progressDialog.setMessage("Loading");
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.show();
        fetchStudentData(username);


        ivBack.setOnClickListener(v -> finish());

        getImage.setOnClickListener(v -> SelectUserProfileImage());


    }

    private void SelectUserProfileImage() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Image For Profile"), pick_image_request);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == pick_image_request && resultCode == RESULT_OK && data != null) {
            filepath = data.getData();
            try {
                bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), filepath);
                profileImage.setImageBitmap(bitmap);
                UserImageSaveToDatabase(bitmap, username);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    private void UserImageSaveToDatabase(Bitmap bitmap, String strTitle) {
        VolleyMultipartRequest volleyMultipartRequest = new VolleyMultipartRequest(Request.Method.POST, Urls.stuimage,
                response -> Toast.makeText(this, "Image saved as profile for " + strTitle, Toast.LENGTH_SHORT).show(),
                error -> {
                    String errorMsg = error.getMessage();
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        errorMsg = new String(error.networkResponse.data);
                    }
                    Log.e("UploadError", errorMsg);
                    Toast.makeText(this, "Upload Error: " + errorMsg, Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> parms = new HashMap<>();
                parms.put("tags", strTitle);
                return parms;
            }

            @Override
            protected Map<String, DataPart> getByteData() throws AuthFailureError {
                Map<String, DataPart> parms = new HashMap<>();
                long imagename = System.currentTimeMillis();
                parms.put("pic", new DataPart(imagename + ".jpeg", getFileDataFromBitmap(bitmap)));
                return parms;
            }
        };

        Volley.newRequestQueue(this).add(volleyMultipartRequest);
    }

    private byte[] getFileDataFromBitmap(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream);
        return byteArrayOutputStream.toByteArray();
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

                            Glide.with(EditProfil.this)
                                    .load(Urls.imageAddress + image)
                                    .placeholder(R.drawable.baseline_person_24)
                                    .error(R.drawable.baseline_person_24)
                                    .into(profileImage);

                            userName.setText(name);
                            userEmail.setText(emailRes);

                            email.setText(emailRes);
                            phoneNumber.setText(number);
                            progressDialog.dismiss();




                        } else {
                            Toast.makeText(EditProfil.this, "No data found.", Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }, error -> {
            Toast.makeText(EditProfil.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
        }) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("username", username);
                return params;
            }
        };

        Volley.newRequestQueue(EditProfil.this).add(request);
    }



}
