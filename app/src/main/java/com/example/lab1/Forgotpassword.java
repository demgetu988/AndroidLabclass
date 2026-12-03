package com.example.lab1;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Forgotpassword extends AppCompatActivity {

    EditText etEmail;
    Button btnforgot;
    TextView tvforgot;
    ProgressDialog pdLoading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgotpassword);

        etEmail = findViewById(R.id.edEmail);
        etEmail.requestFocus();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        btnforgot = findViewById(R.id.btnforgot);
        tvforgot = findViewById(R.id.tvforgot);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        pdLoading = new ProgressDialog(Forgotpassword.this);

        btnforgot.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etEmail.getText().toString().trim();
                if (email.isEmpty()) {
                    tvforgot.setText("Please enter your email!");
                } else if (!NetworkUtils.isInternetConnected(Forgotpassword.this)) {
                    tvforgot.setText("No internet connection!");
                    Toast.makeText(Forgotpassword.this, "No internet connection!", Toast.LENGTH_SHORT).show();
                } else {
                    pdLoading.setMessage("\tLoading...");
                    pdLoading.setCancelable(false);
                    pdLoading.show();
                    new Background(getApplicationContext(), new MyCallback() {
                        @Override
                        public void onResult(String result) {
                            if (pdLoading != null && pdLoading.isShowing()) {
                                pdLoading.dismiss();
                            }
                            Toast.makeText(Forgotpassword.this, result, Toast.LENGTH_LONG).show();
                            tvforgot.setText(result);
                        }
                    }).execute("forgotpassword", email);
                }
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }
}
