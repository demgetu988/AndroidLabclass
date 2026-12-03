package com.example.lab1;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Collections;
import java.util.List;

public class Signup extends AppCompatActivity {

    EditText firstname, middlename, etmail, etpassword, etpassword2, cbeaccount, phonenumber;
    Button btsignup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.signup);

        firstname = findViewById(R.id.firstname);
        middlename = findViewById(R.id.middlename);
        etmail = findViewById(R.id.etEmail);
        etpassword = findViewById(R.id.etPassword);
        etpassword2 = findViewById(R.id.etPassword2);
        cbeaccount = findViewById(R.id.cbeaccount);
        phonenumber = findViewById(R.id.phonenumber);
        btsignup = findViewById(R.id.btsignup);

        firstname.requestFocus();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);

        btsignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String fname = firstname.getText().toString().trim();
                String mname = middlename.getText().toString().trim();
                String email = etmail.getText().toString().trim();
                String macaddress = getMacAddress();
                String myphonenumber = phonenumber.getText().toString().trim();
                String mycbeaccount = cbeaccount.getText().toString().trim();
                String password1 = etpassword.getText().toString();
                String password2 = etpassword2.getText().toString();

                if (fname.isEmpty() || mname.isEmpty() || email.isEmpty() || password1.isEmpty() || password2.isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Please fill all required fields!", Toast.LENGTH_LONG).show();
                } else if (!password1.equals(password2)) {
                    Toast.makeText(getApplicationContext(), "Your passwords do not match!", Toast.LENGTH_LONG).show();
                    new AlertDialog.Builder(Signup.this)
                            .setMessage("Your passwords do not match!")
                            .setPositiveButton("OK", null)
                            .show();
                } else if (!NetworkUtils.isInternetConnected(Signup.this)) {
                    Toast.makeText(getApplicationContext(), "No internet connection!", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(getApplicationContext(), "Working on it!", Toast.LENGTH_SHORT).show();
                    new Background(getApplicationContext(), new MyCallback() {
                        @Override
                        public void onResult(String result) {
                            if ("Signup Success".equals(result)) {
                                Toast.makeText(getApplicationContext(), result, Toast.LENGTH_LONG).show();
                                Intent intent = new Intent(Signup.this, LoginActivity.class);
                                startActivity(intent);
                                finish();
                            } else {
                                Toast.makeText(getApplicationContext(), result, Toast.LENGTH_LONG).show();
                            }
                        }
                    }).execute("signup", fname, mname, email, password1, mycbeaccount, myphonenumber, macaddress);
                }
            }
        });
    }

    public String getMacAddress() {
        try {
            List<NetworkInterface> networkInterfaceList = Collections.list(NetworkInterface.getNetworkInterfaces());
            for (NetworkInterface networkInterface : networkInterfaceList) {
                if (networkInterface.getName().equalsIgnoreCase("wlan0")) {
                    byte[] hardwareAddress = networkInterface.getHardwareAddress();
                    if (hardwareAddress == null) {
                        return "02:00:00:00:00:00";
                    }
                    StringBuilder stringMac = new StringBuilder();
                    for (byte b : hardwareAddress) {
                        String stringMacByte = Integer.toHexString(b & 0xFF);
                        if (stringMacByte.length() == 1) {
                            stringMac.append("0");
                        }
                        stringMac.append(stringMacByte.toUpperCase());
                    }
                    return stringMac.toString();
                }
            }
        } catch (SocketException e) {
            e.printStackTrace();
        }
        return "0";
    }
}
