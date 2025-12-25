package com.example.ewuease;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);  // Make sure this layout exists

        // Start ActivitySplash immediately after MainActivity is created
        Intent intent = new Intent(MainActivity.this, splash.class);
        startActivity(intent);
        finish();  // Optional: finish MainActivity if you don't want to return to it
    }
}
