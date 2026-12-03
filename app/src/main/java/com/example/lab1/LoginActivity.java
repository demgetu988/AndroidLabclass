package com.example.lab1;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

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

public class LoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin;
    TextView tvRegister;
    TextView forgotpassword;
    AlertDialog.Builder builder;
    private Session session;
    ProgressDialog progressDialog;
    String password = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        builder = new AlertDialog.Builder(LoginActivity.this);
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(true);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        forgotpassword = findViewById(R.id.forgotpassword);
        session = new Session(LoginActivity.this);

        SharedPreferences sp1 = this.getSharedPreferences("Login", MODE_PRIVATE);
        String unm = sp1.getString("username", null);
        String pass = sp1.getString("password", null);
        etEmail.setText(unm);
        etEmail.requestFocus();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        etPassword.setText(pass);

        tvRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent4 = new Intent(LoginActivity.this, Signup.class);
                startActivity(intent4);
            }
        });

        forgotpassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent4 = new Intent(LoginActivity.this, Forgotpassword.class);
                startActivity(intent4);
            }
        });

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (emptyValidate(etEmail, etPassword)) {
                    Toast.makeText(getApplicationContext(), "Fill empty fields!", Toast.LENGTH_LONG).show();
                } else if (!NetworkUtils.isInternetConnected(LoginActivity.this)) {
                    Toast.makeText(getApplicationContext(), "No internet connection! Please connect to Wi-Fi or Mobile Data.", Toast.LENGTH_LONG).show();
                } else {
                    String username = etEmail.getText().toString().trim();
                    password = etPassword.getText().toString().trim();
                    progressDialog.show();
                    doBackgroundTask(username, password);
                }
            }
        });
    }

    private boolean emptyValidate(EditText etEmail, EditText etPassword) {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        return email.isEmpty() || password.isEmpty();
    }

    private void doBackgroundTask(final String username, final String password) {
        new Thread(new Runnable() {
            String result = "";
            String errorMsg = null;

            @Override
            public void run() {
                String login_url = "http://10.141.65.6/getlogin.php";
                HttpURLConnection httpURLConnection = null;
                try {
                    URL url = new URL(login_url);
                    httpURLConnection = (HttpURLConnection) url.openConnection();
                    httpURLConnection.setRequestMethod("POST");
                    httpURLConnection.setConnectTimeout(10000);
                    httpURLConnection.setReadTimeout(10000);
                    httpURLConnection.setDoOutput(true);
                    httpURLConnection.setDoInput(true);

                    OutputStream outputStream = httpURLConnection.getOutputStream();
                    BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(outputStream, "UTF-8"));
                    String post_data = URLEncoder.encode("username", "UTF-8") + "=" + URLEncoder.encode(username, "UTF-8") + "&"
                            + URLEncoder.encode("password", "UTF-8") + "=" + URLEncoder.encode(password, "UTF-8");
                    bufferedWriter.write(post_data);
                    bufferedWriter.flush();
                    bufferedWriter.close();
                    outputStream.close();

                    InputStream inputStream = httpURLConnection.getInputStream();
                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = bufferedReader.readLine()) != null) {
                        sb.append(line).append("\n");
                    }
                    bufferedReader.close();
                    inputStream.close();
                    result = sb.toString().trim();
                } catch (IOException e) {
                    e.printStackTrace();
                    errorMsg = e.getMessage();
                } finally {
                    if (httpURLConnection != null) {
                        httpURLConnection.disconnect();
                    }
                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (progressDialog != null && progressDialog.isShowing()) {
                            progressDialog.dismiss();
                        }

                        if (errorMsg != null) {
                            Toast.makeText(getApplicationContext(), "Connection error: " + errorMsg, Toast.LENGTH_LONG).show();
                            return;
                        }

                        String myresult2 = "", name = "", role = "", email = null, fname = "", mname = "";
                        String ownerid = null;
                        try {
                            JSONArray jsonArray = new JSONArray(result);
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject obj = jsonArray.getJSONObject(i);
                                myresult2 = obj.optString("success", "");
                                name = obj.optString("username", "");
                                role = obj.optString("role", "");
                                fname = obj.optString("fname", "");
                                mname = obj.optString("mname", "");
                                email = obj.optString("email", "");
                                ownerid = obj.optString("id", "");
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(getApplicationContext(), "Invalid server response", Toast.LENGTH_LONG).show();
                            return;
                        }

                        if ("true".equals(myresult2.trim())) {
                            String loginemail = etEmail.getText().toString().trim();
                            String loginpassword = etPassword.getText().toString().trim();
                            SharedPreferences sp = getSharedPreferences("Login", MODE_PRIVATE);
                            SharedPreferences.Editor ed = sp.edit();
                            ed.putString("username", loginemail);
                            ed.putString("firstname", fname);
                            ed.putString("middlename", mname);
                            ed.putString("password", loginpassword);
                            ed.putString("ownerid", ownerid);
                            ed.apply();

                            session.setusename(name);
                            session.setid(ownerid);

                            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                            intent.putExtra("username", name);
                            intent.putExtra("role", role);
                            intent.putExtra("firstname", fname);
                            intent.putExtra("middlename", mname);
                            intent.putExtra("email", email);
                            intent.putExtra("ownerid", ownerid);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(getApplicationContext(), "Incorrect Username or Password!", Toast.LENGTH_LONG).show();
                        }
                    }
                });
            }
        }).start();
    }
}
