package com.example.lab1;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class Receive_data extends AppCompatActivity {

    private TextView textView;
    private ProgressBar myprogress;
    private Button btnRefresh;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receive_data);

        myprogress = findViewById(R.id.progress);
        textView = findViewById(R.id.textView);
        btnRefresh = findViewById(R.id.btn_refresh_data);

        btnRefresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadData();
            }
        });

        loadData();
    }

    private void loadData() {
        if (!NetworkUtils.isInternetConnected(this)) {
            myprogress.setVisibility(View.GONE);
            textView.setText("No internet connection. Please connect to Wi-Fi or Mobile Data and tap Refresh.");
            Toast.makeText(this, "No internet connection!", Toast.LENGTH_SHORT).show();
            return;
        }

        myprogress.setVisibility(View.VISIBLE);
        textView.setText("Loading...");
        new FetchDataTask().execute("https://abajifartech.com/mad/getdata.php");
    }

    private class FetchDataTask extends AsyncTask<String, Void, String> {

        private String errorMsg = null;

        @Override
        protected String doInBackground(String... urls) {
            String result = "";
            HttpURLConnection urlConnection = null;

            try {
                URL url = new URL(urls[0]);
                urlConnection = (HttpURLConnection) url.openConnection();
                urlConnection.setRequestMethod("GET");
                urlConnection.setConnectTimeout(10000);
                urlConnection.setReadTimeout(10000);

                int responseCode = urlConnection.getResponseCode();
                InputStream stream = (responseCode >= 200 && responseCode < 400)
                        ? urlConnection.getInputStream()
                        : urlConnection.getErrorStream();

                if (stream == null) {
                    errorMsg = "HTTP Error " + responseCode;
                    return "";
                }

                BufferedReader reader = new BufferedReader(new InputStreamReader(stream, "UTF-8"));
                StringBuilder stringBuilder = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    stringBuilder.append(line).append("\n");
                }

                result = stringBuilder.toString().trim();
                reader.close();
            } catch (Exception e) {
                e.printStackTrace();
                errorMsg = e.getMessage();
            } finally {
                if (urlConnection != null) {
                    urlConnection.disconnect();
                }
            }
            return result;
        }

        @Override
        protected void onPostExecute(String result) {
            myprogress.setVisibility(View.GONE);
            if (errorMsg != null) {
                textView.setText("Failed to load data: " + errorMsg);
            } else if (result != null && !result.isEmpty()) {
                textView.setText(result);
            } else {
                textView.setText("Failed to load data (empty response).");
            }
        }
    }
}
