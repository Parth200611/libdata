package com.mountreachsolution.librogo.Fragment;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.mountreachsolution.librogo.MenuActiity.AboutUsActivity;
import com.mountreachsolution.librogo.MenuActiity.CallActiVity;
import com.mountreachsolution.librogo.MenuActiity.LockActivity;
import com.mountreachsolution.librogo.MenuActiity.NoticeActivity;
import com.mountreachsolution.librogo.MenuActiity.ReportIssueActivity;
import com.mountreachsolution.librogo.MenuActiity.ScanActivity;
import com.mountreachsolution.librogo.R;
import com.mountreachsolution.librogo.common.Urls;

import org.json.JSONObject;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HomeFragment extends Fragment {

    private ViewPager2 viewPager2;
    private TabLayout tabLayout;
    private Handler sliderHandler = new Handler(Looper.getMainLooper());

    TextView tvSeatName;
    String username;
    Button btnFreeze,btnAvailable,btnAbsent;
    ImageView iScan, iCall, iLock, iAbout, iReport, iNotice;
    TextView tScan, tCall, tLock, tAbout, tReport, tNotice;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        SharedPreferences sp = requireActivity().getSharedPreferences("studentSession", Context.MODE_PRIVATE);

        String name = sp.getString("name", "User");
         username = sp.getString("username", "Student");

        viewPager2 = view.findViewById(R.id.imageSlider);
        tabLayout = view.findViewById(R.id.tabIndicator);

         tvSeatName = view.findViewById(R.id.tvSeatName);
         btnFreeze = view.findViewById(R.id.btnFreeze);
         btnAvailable = view.findViewById(R.id.btnAvailable);
         btnAbsent = view.findViewById(R.id.btnAbsent);

        btnFreeze.setOnClickListener(v -> {
            tvSeatName.setBackgroundColor(getResources().getColor(R.color.red));
            updateStatus(username,"Freeze");
        });

        btnAvailable.setOnClickListener(v -> {
            tvSeatName.setBackgroundColor(getResources().getColor(R.color.green));
            updateStatus(username,"Available");
        });

        btnAbsent.setOnClickListener(v -> {
            tvSeatName.setBackgroundColor(getResources().getColor(R.color.yellow));
            updateStatus(username,"Absent");
        });


        // Add drawable images
        List<Integer> images = Arrays.asList(
                R.drawable.image1,
                R.drawable.image2,
                R.drawable.image3
        );

        ImageSliderAdapter adapter = new ImageSliderAdapter(getContext(), images);
        viewPager2.setAdapter(adapter);

        // TabLayout indicators
        new TabLayoutMediator(tabLayout, viewPager2,
                (tab, position) -> {}).attach();

        // Auto-slide every 3 seconds
        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                sliderHandler.removeCallbacks(sliderRunnable);
                sliderHandler.postDelayed(sliderRunnable, 3000); // slide every 3 sec
            }
        });

        iScan = view.findViewById(R.id.iScan);
        iCall = view.findViewById(R.id.icall);
        iLock = view.findViewById(R.id.ilock);
        iAbout = view.findViewById(R.id.iBout);
        iReport = view.findViewById(R.id.ireport);
        iNotice = view.findViewById(R.id.inotoice);  // Notice icon
        // Scan
        iScan.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ScanActivity.class);
            startActivity(intent);
        });

        // Emergency Call
        iCall.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CallActiVity.class);
            startActivity(intent);
        });

        // Lock App
        iLock.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), LockActivity.class);
            startActivity(intent);
        });

        // About Us
        iAbout.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AboutUsActivity.class);
            startActivity(intent);
        });

        // Report
        iReport.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ReportIssueActivity.class);
            startActivity(intent);
        });

        // Notice
        iNotice.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), NoticeActivity.class);
            startActivity(intent);
        });

        fetchSetNumber(username);

        return view;
    }

    private Runnable sliderRunnable = new Runnable() {
        @Override
        public void run() {
            if (viewPager2.getAdapter() != null) {
                int nextPos = (viewPager2.getCurrentItem() + 1) % viewPager2.getAdapter().getItemCount();
                viewPager2.setCurrentItem(nextPos, true);
            }
        }
    };

    @Override
    public void onPause() {
        super.onPause();
        sliderHandler.removeCallbacks(sliderRunnable);
    }

    @Override
    public void onResume() {
        super.onResume();
        sliderHandler.postDelayed(sliderRunnable, 3000);
    }
    private void fetchSetNumber(String username) {

        ProgressDialog progressDialog = new ProgressDialog(getContext());
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        StringRequest stringRequest = new StringRequest(Request.Method.POST, Urls.getSeat,
                response -> {
                    progressDialog.dismiss();

                    try {
                        JSONObject obj = new JSONObject(response);

                        if (obj.getInt("success") == 1) {

                            String setNo = obj.getString("setNo");
                            String status = obj.getString("status");


                            tvSeatName.setText(setNo);
                            if (status.equalsIgnoreCase("Freeze")) {
                                tvSeatName.setBackgroundColor(getResources().getColor(R.color.red));

                            } else if (status.equalsIgnoreCase("Available")) {
                                tvSeatName.setBackgroundColor(getResources().getColor(R.color.green));

                            } else if (status.equalsIgnoreCase("Absent")) {
                                tvSeatName.setBackgroundColor(getResources().getColor(R.color.yellow));
                            }


                        } else {
                            Toast.makeText(getContext(), "No seat found.", Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(getContext(), "Parsing Error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    progressDialog.dismiss();
                    Toast.makeText(getContext(), "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("username", username);
                return params;
            }
        };

        Volley.newRequestQueue(getContext()).add(stringRequest);
    }
    private void updateStatus(String username, String status) {

        ProgressDialog progressDialog = new ProgressDialog(getActivity());
        progressDialog.setMessage("Updating status...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        StringRequest request = new StringRequest(Request.Method.POST, Urls.updateStatuss,
                response -> {

                    progressDialog.dismiss();

                    try {
                        JSONObject obj = new JSONObject(response);

                        if (obj.getInt("success") == 1) {
                            Toast.makeText(getActivity(), "Status updated", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(getActivity(),
                                    obj.getString("message"), Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(getActivity(), "Parsing error", Toast.LENGTH_SHORT).show();
                    }

                }, error -> {
            progressDialog.dismiss();
            Toast.makeText(getActivity(), "Volley Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
        }) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("username", username);
                params.put("status", status);
                return params;
            }
        };

        Volley.newRequestQueue(getActivity()).add(request);
    }


}
