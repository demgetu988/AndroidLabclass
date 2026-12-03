package com.example.lab1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Home extends AppCompatActivity {

    Button sendbt, receivebt, btnLogin, btnShare, btnCheckInternet;
    TextView textView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        textView = findViewById(R.id.tv_connectivity_status);
        sendbt = findViewById(R.id.send);
        receivebt = findViewById(R.id.receive);
        btnLogin = findViewById(R.id.btn_open_login);
        btnShare = findViewById(R.id.btn_open_share);
        btnCheckInternet = findViewById(R.id.btn_check_connectivity);

        updateConnectivityStatus();

        btnCheckInternet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateConnectivityStatus();
                Toast.makeText(Home.this, NetworkUtils.getConnectionStatusText(Home.this), Toast.LENGTH_SHORT).show();
            }
        });

        sendbt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent sendint = new Intent(getApplicationContext(), Send_data.class);
                startActivity(sendint);
            }
        });

        receivebt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent recvint = new Intent(getApplicationContext(), Receive_data.class);
                startActivity(recvint);
            }
        });

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Home.this, LoginActivity.class));
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Home.this, Shareapp.class));
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateConnectivityStatus();
    }

    private void updateConnectivityStatus() {
        String status = NetworkUtils.getConnectionStatusText(this);
        textView.setText("Internet Status: " + status);
    }
}
