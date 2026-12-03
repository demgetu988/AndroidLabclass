package com.example.lab1;

import android.content.Context;
import android.os.AsyncTask;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class Background extends AsyncTask<String, Void, String> {
    Context context;
    private final MyCallback myCallback;

    Background(Context ctx, MyCallback myCallback) {
        context = ctx;
        this.myCallback = myCallback;
    }

    @Override
    protected String doInBackground(String... params) {
        if (params == null || params.length == 0) {
            return "Invalid request";
        }
        String type = params[0];
        String changepassword_url = "http://10.141.65.6/changepassword_android.php";
        String forgot_url = "http://10.141.65.6/forgotpassword_android.php";
        String signup_url = "http://10.141.65.6/signupdata.php";

        if ("signup".equals(type)) {
            String firstname = params[1];
            String middlename = params[2];
            String email = params[3];
            String password1 = params[4];
            String cbeaccount = params[5];
            String phonenumber = params[6];
            String macaddress = params[7];
            try {
                String post_data = URLEncoder.encode("firstname", "UTF-8") + "=" + URLEncoder.encode(firstname, "UTF-8") + "&" +
                        URLEncoder.encode("middlename", "UTF-8") + "=" + URLEncoder.encode(middlename, "UTF-8") + "&" +
                        URLEncoder.encode("email", "UTF-8") + "=" + URLEncoder.encode(email, "UTF-8") + "&" +
                        URLEncoder.encode("cbeaccount", "UTF-8") + "=" + URLEncoder.encode(cbeaccount, "UTF-8") + "&" +
                        URLEncoder.encode("phonenumber", "UTF-8") + "=" + URLEncoder.encode(phonenumber, "UTF-8") + "&" +
                        URLEncoder.encode("password", "UTF-8") + "=" + URLEncoder.encode(password1, "UTF-8") + "&" +
                        URLEncoder.encode("macaddress", "UTF-8") + "=" + URLEncoder.encode(macaddress, "UTF-8") + "&" +
                        URLEncoder.encode("appname", "UTF-8") + "=" + URLEncoder.encode("cybernet_work", "UTF-8");
                return performPost(signup_url, post_data);
            } catch (IOException e) {
                e.printStackTrace();
                return "Connection error: " + e.getMessage();
            }
        } else if ("forgotpassword".equals(type)) {
            String email = params[1];
            try {
                String post_data = URLEncoder.encode("email", "UTF-8") + "=" + URLEncoder.encode(email, "UTF-8");
                return performPost(forgot_url, post_data);
            } catch (IOException e) {
                e.printStackTrace();
                return "Connection error: " + e.getMessage();
            }
        } else if ("changepassword".equals(type)) {
            String oldpassword = params[1];
            String newpassword = params[2];
            String ownerid = params[3];
            try {
                String post_data = URLEncoder.encode("oldpassword", "UTF-8") + "=" + URLEncoder.encode(oldpassword, "UTF-8") + "&" +
                        URLEncoder.encode("newpassword", "UTF-8") + "=" + URLEncoder.encode(newpassword, "UTF-8") + "&" +
                        URLEncoder.encode("ownerid", "UTF-8") + "=" + URLEncoder.encode(ownerid, "UTF-8");
                return performPost(changepassword_url, post_data);
            } catch (IOException e) {
                e.printStackTrace();
                return "Connection error: " + e.getMessage();
            }
        }
        return "Unknown request type";
    }

    private String performPost(String targetUrl, String postData) throws IOException {
        HttpURLConnection httpURLConnection = null;
        try {
            URL url = new URL(targetUrl);
            httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setConnectTimeout(10000);
            httpURLConnection.setReadTimeout(10000);
            httpURLConnection.setDoOutput(true);
            httpURLConnection.setDoInput(true);

            OutputStream outputStream = httpURLConnection.getOutputStream();
            BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(outputStream, "UTF-8"));
            bufferedWriter.write(postData);
            bufferedWriter.flush();
            bufferedWriter.close();
            outputStream.close();

            int responseCode = httpURLConnection.getResponseCode();
            InputStream inputStream = (responseCode >= 200 && responseCode < 400)
                    ? httpURLConnection.getInputStream()
                    : httpURLConnection.getErrorStream();

            if (inputStream == null) {
                return "Server returned HTTP " + responseCode;
            }

            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"));
            StringBuilder result = new StringBuilder();
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                result.append(line);
            }
            bufferedReader.close();
            inputStream.close();
            return result.toString().trim();
        } finally {
            if (httpURLConnection != null) {
                httpURLConnection.disconnect();
            }
        }
    }

    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);
        if (myCallback != null) {
            myCallback.onResult(result != null ? result : "No response from server");
        }
    }
}
