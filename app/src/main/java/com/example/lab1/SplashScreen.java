package com.example.lab1;


import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
public class SplashScreen extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        Thread welcometh=new Thread(){
            @Override
            public void run()
            {
                try
                {
                    super.run();
                    sleep(3000);

                }
                catch (Exception e)
                {

                }
                finally
                {
                    Intent i=new Intent(SplashScreen.this,Home.class);
                    startActivity(i);
                    finish();
                }
            }
        };
        welcometh.start();
    }

}
