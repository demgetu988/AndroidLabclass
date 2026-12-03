package com.example.lab1;

import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class Send_data extends AppCompatActivity {

    EditText name, email;
    Button savebt, updatebt, deletebt;
    TextView txtView;
    private static final String TAG = "Send_data";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send_data);

        name = findViewById(R.id.name_edit);
        email = findViewById(R.id.email_edit);
        txtView = findViewById(R.id.result_tv);
        savebt = findViewById(R.id.submit);
        updatebt = findViewById(R.id.update);
        deletebt = findViewById(R.id.delete);

        savebt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendRequest("register");
            }
        });

        updatebt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendRequest("update");
            }
        });

        deletebt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendRequest("delete");
            }
        });
    }

    private void sendRequest(String operation) {
        String nameText = name.getText().toString().trim();
        String emailText = email.getText().toString().trim();

        if (nameText.isEmpty() || emailText.isEmpty()) {
            Toast.makeText(this, "Please enter both name and email", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!NetworkUtils.isInternetConnected(this)) {
            txtView.setText("No internet connection!");
            Toast.makeText(this, "No internet connection!", Toast.LENGTH_SHORT).show();
            return;
        }

        txtView.setText("Sending request...");
        new PostDataTask().execute(operation, nameText, emailText);
    }

    private class PostDataTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            String url_register = "https://abajifartech.com/mad/insert_data.php";
            String url_update = "https://abajifartech.com/mad/update_data_test.php";
            String url_delete = "https://abajifartech.com/mad/delete_data_test.php";

            String operation = params[0];
            String nameParam = params[1];
            String emailParam = params[2];

            String targetUrl;
            if ("register".equals(operation)) {
                targetUrl = url_register;
            } else if ("update".equals(operation)) {
                targetUrl = url_update;
            } else if ("delete".equals(operation)) {
                targetUrl = url_delete;
            } else {
                return "Unknown operation";
            }

            HttpURLConnection connection = null;
            try {
                URL url = new URL(targetUrl);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                String postData = "name=" + URLEncoder.encode(nameParam, "UTF-8")
                        + "&email=" + URLEncoder.encode(emailParam, "UTF-8");

                OutputStream outputStream = connection.getOutputStream();
                outputStream.write(postData.getBytes("UTF-8"));
                outputStream.flush();
                outputStream.close();

                int responseCode = connection.getResponseCode();
                InputStream stream = (responseCode >= 200 && responseCode < 400)
                        ? connection.getInputStream()
                        : connection.getErrorStream();

                if (stream == null) {
                    return "Server returned HTTP " + responseCode;
                }

                BufferedReader reader = new BufferedReader(new InputStreamReader(stream, "UTF-8"));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                return response.toString();
            } catch (Exception e) {
                Log.e(TAG, "Error posting data", e);
                return "Error: " + e.getMessage();
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            if (result != null && !result.isEmpty()) {
                txtView.setText(result);
                Log.d(TAG, "Server Response: " + result);
            } else {
                txtView.setText("Failed to get server response.");
                Log.e(TAG, "Failed to get server response");
            }
        }
    }
}
