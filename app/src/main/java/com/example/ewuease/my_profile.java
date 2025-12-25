package com.example.ewuease;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import org.json.JSONObject;

import java.io.IOException;

public class my_profile extends AppCompatActivity {

    private TextView showNameBox, showIdBox;
    private OkHttpClient client;
    String sessionId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_profile);

        // Initialize TextViews
        showNameBox = findViewById(R.id.show_name_box);
        showIdBox = findViewById(R.id.show_id_box);

        // Initialize OkHttpClient
        client = new OkHttpClient();
        ImageView homeIcon = findViewById(R.id.home_icon);
        // Get the session ID from the intent
         sessionId = getIntent().getStringExtra("SessionID");

        // Fetch student profile details
        if (sessionId != null) {
            fetchStudentProfile(sessionId);
        }



        // Set up padding for system bars (optional based on your UI design)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Handle click on my_routine_selector
        homeIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an Intent to start MyProfileActivity
                Intent intent = new Intent(my_profile.this, menu.class);
                intent.putExtra("SessionID", sessionId);
                startActivity(intent);
            }
        });

        findViewById(R.id.logout_icon).setOnClickListener(v -> {
            if (sessionId != null) {
                // Create an AlertDialog to confirm logout
                androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);

                // Set dialog properties
                builder.setTitle("Logout")
                        .setMessage("Are you sure you want to logout?")
                        .setCancelable(false);

                // Create custom buttons
                builder.setPositiveButton("Yes", (dialog, which) -> logoutUser(sessionId));
                builder.setNegativeButton("No", (dialog, which) -> dialog.dismiss());

                // Create the dialog
                androidx.appcompat.app.AlertDialog dialog = builder.create();

                // Customize dialog appearance
                dialog.setOnShowListener(d -> {
                    dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setTextColor(android.graphics.Color.RED);
                    dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEGATIVE).setTextColor(android.graphics.Color.BLUE);

                    // Set rounded outline for dialog
                    android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
                    drawable.setColor(android.graphics.Color.WHITE);
                    drawable.setStroke(3, android.graphics.Color.parseColor("#FF0000"));
                    drawable.setCornerRadius(16);

                    // Apply rounded background
                    dialog.getWindow().setBackgroundDrawable(drawable);
                });

                // Show the dialog
                dialog.show();
            } else {
                Toast.makeText(my_profile.this, "Session ID is missing!", Toast.LENGTH_SHORT).show();
            }
        });

    }
    private void logoutUser(String sessionId) {
        String logoutUrl = "https://portal.ewubd.edu/Account/LogOut";

        // Create request with the session ID
        Request logoutRequest = new Request.Builder()
                .url(logoutUrl)
                .header("Cookie", "ASP.NET_SessionId=" + sessionId)
                .build();

        client.newCall(logoutRequest).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(my_profile.this, "Logout failed", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    // Redirect to login activity on successful logout
                    runOnUiThread(() -> {
                        Toast.makeText(my_profile.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(my_profile.this, login.class);
                        // Clear activity stack
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish(); // Finish the current activity
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(my_profile.this, "Logout failed", Toast.LENGTH_SHORT).show());
                }
            }
        });
    }
    private void fetchStudentProfile(String sessionId) {
        String profileUrl = "https://portal.ewubd.edu/api/StudentProfile/GetStudentProfile";

        // Create request with the session ID
        Request profileRequest = new Request.Builder()
                .url(profileUrl)
                .header("Cookie", "ASP.NET_SessionId=" + sessionId)
                .header("Referer", "https://portal.ewubd.edu/Home/Profile")
                .build();

        client.newCall(profileRequest).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(my_profile.this, "Failed to fetch profile", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        // Parse the JSON response
                        JSONObject jsonResponse = new JSONObject(response.body().string());

                        // Extract values from the JSON
                        String studentId = jsonResponse.optString("StudentId");
                        String firstName = jsonResponse.optString("FirstName", "");
                        String lastName = jsonResponse.optString("LastName", "");
                        String studentName = firstName;
                        String programName = jsonResponse.optString("ProgramName", "N/A");
                        String cgpa = jsonResponse.optString("CGPA", "N/A");
                        String creditsCompleted = jsonResponse.optString("CreditsCompleted", "N/A");
                        String permanentAddress = jsonResponse.optString("PermanentAddress", "N/A");
                        String advisor = jsonResponse.optString("Mentor", "N/A");
                        String advisor_email = jsonResponse.optString("MentorEmail", "N/A");
                        String dobFull = jsonResponse.optString("DateofBirth", "N/A");
                        String dob = (dobFull.length() >= 10) ? dobFull.substring(0, 10) : dobFull;
                        String StartedSemester = jsonResponse.optString("StartedSemester", "N/A");


                        // Update UI on the main thread
                        runOnUiThread(() -> {
                            showNameBox.setText(studentName);  // Display Name
                            showIdBox.setText(studentId);      // Display ID

                            // Update additional TextViews
                            TextView enrolledProgramValue = findViewById(R.id.enrolled_program_value);
                            TextView cgpaValue = findViewById(R.id.cgpa_value);
                            TextView creditCompletedValue = findViewById(R.id.credit_completed_value);
                            TextView permanentaddressValue = findViewById(R.id.permanent_address_value);
                            TextView advisorvalue= findViewById(R.id.advisor_value);
                            TextView advisoremailvalue= findViewById(R.id.advisor_email_value);
                            TextView dobvalue= findViewById(R.id.dob_value);
                            TextView startedsemvalue= findViewById(R.id.started_sem_value);

                            enrolledProgramValue.setText(programName);  // Display Program Name
                            cgpaValue.setText(cgpa);                   // Display CGPA
                            creditCompletedValue.setText(creditsCompleted); // Display Credits Completed
                            permanentaddressValue.setText(permanentAddress); // Display Permanent Address
                            advisorvalue.setText(advisor);
                            advisoremailvalue.setText(advisor_email);
                            dobvalue.setText(dob);
                            startedsemvalue.setText(StartedSemester);

                        });

                    } catch (Exception e) {
                        runOnUiThread(() -> Toast.makeText(my_profile.this, "Error parsing data", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    runOnUiThread(() -> Toast.makeText(my_profile.this, "Unauthorized or Failed", Toast.LENGTH_SHORT).show());
                }
            }
        });
    }

}
