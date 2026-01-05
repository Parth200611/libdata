package com.mountreachsolution.librogo.ProfilFFragment;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.mountreachsolution.librogo.R;
import com.mountreachsolution.librogo.common.Urls;

import org.json.JSONArray;
import org.json.JSONObject;

public class LabDetailsActity extends AppCompatActivity {
    ImageView iv_back;
    TextView tv_title;

    // CardView Data
    ImageView iv_lab_image;
    TextView tv_name, tv_address, tv_mobile, tv_email, tv_latitude, tv_longitude;
    TextView tv_starttime, tv_endtime, tv_ac, tv_normal;

    // Buttons
    Button btn_call, btn_map;

    String mobileno,latitude,longitude;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lab_details_actity);

        // Toolbar
        iv_back = findViewById(R.id.iv_back);
        tv_title = findViewById(R.id.tv_title);

        // Image
        iv_lab_image = findViewById(R.id.iv_lab_image);

        // Text Fields
        tv_name = findViewById(R.id.tv_name);
        tv_address = findViewById(R.id.tv_address);
        tv_mobile = findViewById(R.id.tv_mobile);
        tv_email = findViewById(R.id.tv_email);
        tv_latitude = findViewById(R.id.tv_latitude);
        tv_longitude = findViewById(R.id.tv_longitude);
        tv_starttime = findViewById(R.id.tv_starttime);
        tv_endtime = findViewById(R.id.tv_endtime);
        tv_ac = findViewById(R.id.tv_ac);
        tv_normal = findViewById(R.id.tv_normal);

        // Buttons
        btn_call = findViewById(R.id.btn_call);
        btn_map = findViewById(R.id.btn_map);

        iv_back.setOnClickListener(v -> onBackPressed());
        btn_call.setOnClickListener(v -> makePhoneCall());
        btn_map.setOnClickListener(v -> openMapActivity());

        loadLabData();


    }
    private void openMapActivity() {

        if (latitude == null || longitude == null ||
                latitude.isEmpty() || longitude.isEmpty()) {

            Toast.makeText(this, "Coordinates not available", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(LabDetailsActity.this, MapsActivity.class);

        intent.putExtra("latitude", latitude);
        intent.putExtra("longitude", longitude);

        startActivity(intent);
    }

    private void makePhoneCall() {

        if (mobileno == null || mobileno.isEmpty()) {
            Toast.makeText(this, "Mobile number not available", Toast.LENGTH_SHORT).show();
            return;
        }

        String dial = "tel:" + mobileno;

        // No permission required, opens dialer directly
        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse(dial));
        startActivity(intent);
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                makePhoneCall();
            } else {
                Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }



    private void loadLabData() {

        String url = "https://yourdomain.com/get_all_libdata.php";

        ProgressDialog pd = new ProgressDialog(this);
        pd.setMessage("Loading...");
        pd.setCancelable(false);
        pd.show();

        StringRequest request = new StringRequest(Request.Method.GET, Urls.getlib,
                response -> {
                    pd.dismiss();
                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        if (jsonObject.getInt("success") == 1) {

                            JSONArray dataArray = jsonObject.getJSONArray("data");

                            // Fetch first record (You can use a loop if needed)
                            JSONObject obj = dataArray.getJSONObject(0);

                            String name = obj.getString("name");
                            String address = obj.getString("address");
                             mobileno = obj.getString("mobileno");
                            String email = obj.getString("email");
                             latitude = obj.getString("lattitude");
                             longitude = obj.getString("logitude");
                            String starttime = obj.getString("starttime");
                            String endtime = obj.getString("endtime");
                            String ac = obj.getString("ac");
                            String normal = obj.getString("normal");
                            String image = obj.getString("image");

                            // Set Data to Views
                            tv_name.setText(name);
                            tv_address.setText("Address: " + address);
                            tv_mobile.setText("Mobile: " + mobileno);
                            tv_email.setText("Email: " + email);
                            tv_latitude.setText("Latitude: " + latitude);
                            tv_longitude.setText("Longitude: " + longitude);
                            tv_starttime.setText("Start Time: " + starttime);
                            tv_endtime.setText("End Time: " + endtime);
                            tv_ac.setText("AC: " + ac);
                            tv_normal.setText("Normal: " + normal);

                            // Load Image
                            Glide.with(LabDetailsActity.this)
                                    .load(Urls.imageAddress + image)
                                    .placeholder(R.drawable.baseline_person_24)
                                    .error(R.drawable.baseline_person_24)
                                    .into(iv_lab_image);

                        } else {
                            Toast.makeText(this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    pd.dismiss();
                    Toast.makeText(this, "Volley Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(this).add(request);
    }

}