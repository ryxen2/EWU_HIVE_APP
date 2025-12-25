package com.example.ewuease;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class splash extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        // Apply window insets (system bars)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Find the "Get Started" button (ImageView)
        ImageView getStartedButton = findViewById(R.id.get_started_button);

        // Set a listener to handle the click event
        getStartedButton.setOnClickListener(v -> {
            // Create an Intent to start the Login activity
            Intent intent = new Intent(splash.this, login.class);
            // Start the Login activity
            startActivity(intent);
            // Optionally, you can finish the current activity so it doesn't remain in the back stack
            finish();
        });
    }
}
