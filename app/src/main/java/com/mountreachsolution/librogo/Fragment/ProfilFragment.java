package com.mountreachsolution.librogo.Fragment;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.mountreachsolution.librogo.ProfilFFragment.EditProfil;
import com.mountreachsolution.librogo.ProfilFFragment.LabDetailsActity;
import com.mountreachsolution.librogo.ProfilFFragment.PriacyActiity;
import com.mountreachsolution.librogo.ProfilFFragment.UpdateActity;
import com.mountreachsolution.librogo.R;
import com.mountreachsolution.librogo.WelcomeActivity;
import com.mountreachsolution.librogo.common.Urls;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfilFragment extends Fragment {

    TextView profileName, profileJob, logoutText;
    LinearLayout UpdateData, LabDetails, privacyRow;
    ImageView editIcon;
    CircleImageView ipLogo;
    ProgressDialog progressDialog;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_profil, container, false);

        // -------------------------------
        // INITIALIZE ALL VIEWS
        // -------------------------------
        profileName = root.findViewById(R.id.profileName);
        profileJob = root.findViewById(R.id.profileJob);
        logoutText = root.findViewById(R.id.logoutText);

        UpdateData = root.findViewById(R.id.UpdateData);
        LabDetails = root.findViewById(R.id.LabDetails);
        privacyRow = root.findViewById(R.id.privacyRow);
        editIcon = root.findViewById(R.id.editIcon);
        ipLogo=root.findViewById(R.id.profileImage);

        // -----------------------------------
        // GET DATA FROM SHARED PREFERENCES
        // -----------------------------------
        SharedPreferences sp = requireActivity().getSharedPreferences("studentSession", Context.MODE_PRIVATE);

        String name = sp.getString("name", "User");
        String username = sp.getString("username", "Student");

        // -----------------------------------
        // SET DATA TO TEXTVIEWS
        // -----------------------------------
        profileName.setText(name);
        profileJob.setText(username);

        // -----------------------------------
        // CLICK LISTENERS
        // -----------------------------------

        UpdateData.setOnClickListener(v -> {
           Intent i = new Intent(getContext(), UpdateActity.class);
           startActivity(i);

        });

        LabDetails.setOnClickListener(v -> {
            Intent i = new Intent(getContext(), LabDetailsActity.class);
            startActivity(i);
        });

        privacyRow.setOnClickListener(v -> {
            Intent i = new Intent(getContext(), PriacyActiity.class);
            startActivity(i);
        });

        editIcon.setOnClickListener(v -> {
            Intent i = new Intent(getContext(), EditProfil.class);
            startActivity(i);
        });

        logoutText.setOnClickListener(v -> {
            SharedPreferences.Editor editor = sp.edit();
            editor.clear();
            editor.apply();

            Intent i = new Intent(getActivity(), WelcomeActivity.class);
            startActivity(i);
            requireActivity().finish();
        });

        progressDialog = new ProgressDialog(getContext());
        progressDialog.setMessage("Loading");
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.show();
        fetchStudentData(username);



        return root;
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
                            String email = s.getString("email");
                            String address = s.getString("address");
                            String adharno = s.getString("adharno");
                            String domain = s.getString("domain");
                            String roomtype = s.getString("roomtype");
                            String paymentmode = s.getString("paymentmode");
                            String usernameRes = s.getString("username");
                            String setNo = s.getString("setNo");
                            String date = s.getString("date");
                            String image = s.getString("image");

                            Glide.with(getContext())
                                    .load(Urls.imageAddress + image)
                                    .placeholder(R.drawable.baseline_person_24)
                                    .error(R.drawable.baseline_person_24)
                                    .into(ipLogo);
                            progressDialog.dismiss();



                        } else {
                            Toast.makeText(getActivity(), "No data found.", Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }, error -> {
            Toast.makeText(getActivity(), "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
        }) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("username", username);
                return params;
            }
        };

        Volley.newRequestQueue(requireActivity()).add(request);
    }

}
