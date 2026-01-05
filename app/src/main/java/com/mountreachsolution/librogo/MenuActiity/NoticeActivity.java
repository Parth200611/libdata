package com.mountreachsolution.librogo.MenuActiity;

import static java.security.AccessController.getContext;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.mountreachsolution.librogo.NoticeAdapter;
import com.mountreachsolution.librogo.NoticeModel;
import com.mountreachsolution.librogo.R;
import com.mountreachsolution.librogo.common.Urls;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class NoticeActivity extends AppCompatActivity {

    RecyclerView rvNotice;
    TextView noData;
    NoticeAdapter noticeAdapter;
    ArrayList<NoticeModel> noticeList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notice);

        rvNotice  = findViewById(R.id.rvHomeFrgmentCategory);
        noData    = findViewById(R.id.NoData);

        // RecyclerView vertical list
        rvNotice.setLayoutManager(new LinearLayoutManager(NoticeActivity.this, LinearLayoutManager.VERTICAL, false));

        fetchNotices();

    }

    private void fetchNotices() {

        String url = "https://yourdomain.com/get_notices.php"; // Change your URL

        StringRequest request = new StringRequest(Request.Method.POST, Urls.getNotice,response -> {


            try {
                JSONObject obj = new JSONObject(response);

                if (obj.getInt("success") == 1) {

                    JSONArray array = obj.getJSONArray("notice");

                    noticeList.clear();

                    for (int i = 0; i < array.length(); i++) {
                        JSONObject row = array.getJSONObject(i);

                        noticeList.add(new NoticeModel(
                                row.getString("id"),
                                row.getString("title"),
                                row.getString("dis"),
                                row.getString("time"),
                                row.getString("date"),
                                row.getString("image")
                        ));
                    }

                    // Set adapter
                    noticeAdapter = new NoticeAdapter(NoticeActivity.this, noticeList);
                    rvNotice.setAdapter(noticeAdapter);

                    // Show list
                    rvNotice.setVisibility(View.VISIBLE);
                    noData.setVisibility(View.GONE);

                } else {
                    rvNotice.setVisibility(View.GONE);
                    noData.setVisibility(View.VISIBLE);
                }

            } catch (Exception e) {
                rvNotice.setVisibility(View.GONE);
                noData.setVisibility(View.VISIBLE);
            }

        }, error -> {
            rvNotice.setVisibility(View.GONE);
            noData.setVisibility(View.VISIBLE);
        });

        Volley.newRequestQueue(NoticeActivity.this).add(request);
    }
}