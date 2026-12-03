package com.example.lab1;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Shareapp extends AppCompatActivity {

    private TextView tvInternetStatus;
    private Button btnCheckInternet;
    private Button btnShareApp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.shareapp);

        tvInternetStatus = findViewById(R.id.tv_internet_status);
        btnCheckInternet = findViewById(R.id.btn_check_internet);
        btnShareApp = findViewById(R.id.btn_share_app);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        updateInternetStatus();

        btnCheckInternet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateInternetStatus();
                Toast.makeText(Shareapp.this, NetworkUtils.getConnectionStatusText(Shareapp.this), Toast.LENGTH_SHORT).show();
            }
        });

        btnShareApp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareApp();
            }
        });
    }

    private void updateInternetStatus() {
        if (internetIsConnected()) {
            tvInternetStatus.setText("Internet Connected: " + NetworkUtils.getConnectionStatusText(this));
        } else {
            tvInternetStatus.setText("No Internet Connection");
        }
    }

    private void shareApp() {
        try {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name));
            String shareMessage = "\nLet me recommend sharing application\n\n"
                    + "https://play.google.com/store/apps/details?id=" + getPackageName() + "\n\n";
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
            startActivity(Intent.createChooser(shareIntent, "Choose one"));
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Unable to share app", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_main, menu);
        return super.onCreateOptionsMenu(menu);
    }

    public boolean internetIsConnected() {
        return NetworkUtils.isInternetConnected(this);
    }
}
