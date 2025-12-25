package com.example.ewuease;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class menu extends AppCompatActivity {

    private TextView showNameBox, showIdBox;
    private OkHttpClient client;
    TextView time_remaining ;
    TextView next_class_name  ;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu);

        // Initialize TextViews
        showNameBox = findViewById(R.id.show_name_box);
        showIdBox = findViewById(R.id.show_id_box);
        // Initialize OkHttpClient
        client = new OkHttpClient();
        ImageView profileIcon = findViewById(R.id.profile_icon);
        time_remaining = findViewById(R.id.time_remaining);
        next_class_name = findViewById(R.id.next_class_name);
        ImageView notificationIcon = findViewById(R.id.notification_icon);

        // Get the session ID from the intent
        String sessionId = getIntent().getStringExtra("SessionID");
        fetchSemesterData(sessionId);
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

        profileIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an Intent to start MyProfileActivity
                Intent intent = new Intent(menu.this, my_profile.class);
                intent.putExtra("SessionID", sessionId);
                startActivity(intent);
            }
        });
        notificationIcon.setOnClickListener(new View.OnClickListener() {
            boolean isYellow = false;  // To track the current state of the icon
            long nextClassTime = Long.MAX_VALUE;  // Variable to hold the next class time

            @SuppressLint("ScheduleExactAlarm")
            @Override
            public void onClick(View v) {
                if (isYellow) {
                    notificationIcon.setImageResource(R.drawable.notification_icon); // Set to normal icon
                    // Disable notifications by canceling the scheduled alarm
                    cancelNotification();
                    // Show a Toast message
                    Toast.makeText(menu.this, "Notifications are OFF", Toast.LENGTH_SHORT).show();
                } else {
                    notificationIcon.setImageResource(R.drawable.notification_icon_yellow); // Set to yellow icon
                    // Trigger notification if next class time is available
                    if (nextClassTime != Long.MAX_VALUE) {
                        scheduleNotification(nextClassTime); // Schedule notification 5 minutes before class
                    }
                    // Show a Toast message
                    Toast.makeText(menu.this, "You will be notified 1 hour before classes!", Toast.LENGTH_SHORT).show();
                }
                isYellow = !isYellow; // Toggle the state
            }
        });


        // Handle click on my_routine_selector
        findViewById(R.id.my_routine_selector).setOnClickListener(v -> {
            if (sessionId != null) {
                Intent intent = new Intent(menu.this, my_routine.class);
                intent.putExtra("SessionID", sessionId);
                startActivity(intent);
            } else {
                Toast.makeText(menu.this, "Session ID is missing!", Toast.LENGTH_SHORT).show();
            }
        });

        // Handle click on custom_routine_selector
        findViewById(R.id.custome_routine_selector).setOnClickListener(v -> {
            if (sessionId != null) {
                Intent intent = new Intent(menu.this, custom_routine.class);
                intent.putExtra("SessionID", sessionId);
                startActivity(intent);
            } else {
                Toast.makeText(menu.this, "Session ID is missing!", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.about_this_app_selector).setOnClickListener(v -> {
            if (sessionId != null) {
                Intent intent = new Intent(menu.this, about_this_app.class);
                startActivity(intent);
            } else {
                Toast.makeText(menu.this, "Session ID is missing!", Toast.LENGTH_SHORT).show();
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
                Toast.makeText(menu.this, "Session ID is missing!", Toast.LENGTH_SHORT).show();
            }
        });

        createNotificationChannel(); // Move this outside of onCreate()
    }
    private void cancelNotification() {
        // Get the AlarmManager system service
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    menu.this,
                    0,
                    new Intent(menu.this, NotificationReceiver.class),
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE // Add FLAG_IMMUTABLE
            );
            alarmManager.cancel(pendingIntent); // Cancel any previously set notification
        }
    }

    private void fetchSemesterData(String sessionId) {
        String semesterUrl = "https://portal.ewubd.edu/api/utility/GetSemesterForDropDown";

        Request semesterRequest = new Request.Builder()
                .url(semesterUrl)
                .header("Cookie", "ASP.NET_SessionId=" + sessionId)
                .header("Referer", "https://portal.ewubd.edu/Home/ClassSchedule")
                .build();

        client.newCall(semesterRequest).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(menu.this, "Failed to fetch semester data", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        JSONArray jsonResponse = new JSONArray(response.body().string());
                        int highestSemesterId = 0;

                        // Find the highest SemesterId
                        for (int i = 0; i < jsonResponse.length(); i++) {
                            JSONObject semester = jsonResponse.getJSONObject(i);
                            int semesterId = semester.getInt("SemesterId");
                            if (semesterId > highestSemesterId) {
                                highestSemesterId = semesterId;
                            }
                        }

                        // Fetch courses for the highest SemesterId
                        fetchCoursesForSemester(sessionId, highestSemesterId-1);

                    } catch (Exception e) {
                        runOnUiThread(() -> Toast.makeText(menu.this, "Error parsing semester data", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    runOnUiThread(() -> Toast.makeText(menu.this, "Failed to fetch semester data", Toast.LENGTH_SHORT).show());
                }
            }
        });
    }

    private void fetchCoursesForSemester(String sessionId, int semesterId) {
        String coursesUrl = "https://portal.ewubd.edu/api/Advising/GetSemesterStudentWiseAdvisingCourseListStudent/" + semesterId;

        Request coursesRequest = new Request.Builder()
                .url(coursesUrl)
                .header("Cookie", "ASP.NET_SessionId=" + sessionId)
                .header("Referer", "https://portal.ewubd.edu/Home/ClassSchedule")
                .build();

        client.newCall(coursesRequest).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(menu.this, "Failed to fetch courses", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        JSONArray courses = new JSONArray(response.body().string());
                        if (courses.length() > 0) {
                            findNextClass(courses);
                        } else {
                            // Retry with a lower SemesterId
                            fetchCoursesForSemester(sessionId, semesterId - 1);
                        }
                    } catch (Exception e) {
                        runOnUiThread(() -> Toast.makeText(menu.this, "Error parsing courses", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    runOnUiThread(() -> Toast.makeText(menu.this, "No courses found for this semester", Toast.LENGTH_SHORT).show());
                }
            }
        });
    }

    private void findNextClass(JSONArray courses) {
        try {
            long currentTime = System.currentTimeMillis();
            long nextClassTime = Long.MAX_VALUE;
            String nextClassInfo = "";

            Log.d("NextClassDebug", "Current time: " + currentTime);

            for (int i = 0; i < courses.length(); i++) {
                JSONObject course = courses.getJSONObject(i);
                String timeSlot = course.optString("TimeSlotName", "");
                String courseCode = course.optString("CourseCode", "");
                String roomName = course.optString("RoomName", "N/A");
                String formattedRoomName = formatRoomName(roomName);

                Log.d("NextClassDebug", "Processing course: " + courseCode + ", TimeSlot: " + timeSlot);

                if (!timeSlot.isEmpty()) {
                    String[] parts = timeSlot.split(" ");
                    if (parts.length < 2) {
                        Log.e("NextClassDebug", "Invalid timeSlot format: " + timeSlot);
                        continue;
                    }

                    String days = parts[0];  // Days like "MTW"
                    String timeRange = parts[1];  // Time range like "10:10AM-11:40AM"

                    // Extract the start time from the time range
                    String startTime = timeRange.split("-")[0];
                    Log.d("NextClassDebug", "Days: " + days + ", StartTime: " + startTime);

                    // Convert start time to a timestamp
                    SimpleDateFormat sdf = new SimpleDateFormat("hh:mma", Locale.getDefault());
                    Date startDate = sdf.parse(startTime);

                    if (startDate == null) {
                        Log.e("NextClassDebug", "Failed to parse start time: " + startTime);
                        continue;
                    }

                    Calendar now = Calendar.getInstance();

                    // Set day-specific offsets
                    for (char day : days.toCharArray()) {
                        int dayOfWeek = getDayOfWeek(day);
                        if (dayOfWeek == -1) {
                            Log.e("NextClassDebug", "Invalid day character: " + day);
                            continue;
                        }

                        Calendar classCalendar = Calendar.getInstance();
                        classCalendar.setTime(startDate);
                        classCalendar.set(Calendar.DAY_OF_WEEK, dayOfWeek);
                        classCalendar.set(Calendar.YEAR, now.get(Calendar.YEAR));
                        classCalendar.set(Calendar.MONTH, now.get(Calendar.MONTH));
                        classCalendar.set(Calendar.WEEK_OF_YEAR, now.get(Calendar.WEEK_OF_YEAR));

                        // Adjust to next week if the calculated time is in the past
                        if (classCalendar.getTimeInMillis() <= currentTime) {
                            classCalendar.add(Calendar.WEEK_OF_YEAR, 1);
                        }

                        long classTime = classCalendar.getTimeInMillis();

                        if (classTime > currentTime && classTime < nextClassTime) {
                            // Class is upcoming
                            nextClassTime = classTime;
                            nextClassInfo = "Next Class is " + courseCode + " in " + formattedRoomName;
                        } else {
                            // Check if the class is ongoing
                            String endTime = timeRange.split("-")[1]; // Extract end time from the time range
                            Date endDate = sdf.parse(endTime);

                            if (endDate != null) {
                                Calendar endCalendar = Calendar.getInstance();
                                endCalendar.setTime(endDate);
                                endCalendar.set(Calendar.DAY_OF_WEEK, dayOfWeek);
                                endCalendar.set(Calendar.YEAR, now.get(Calendar.YEAR));
                                endCalendar.set(Calendar.MONTH, now.get(Calendar.MONTH));
                                endCalendar.set(Calendar.WEEK_OF_YEAR, now.get(Calendar.WEEK_OF_YEAR));

                                // Adjust to next week if the calculated end time is in the past
                                if (endCalendar.getTimeInMillis() <= currentTime) {
                                    endCalendar.add(Calendar.WEEK_OF_YEAR, 1);
                                }

                                long classEndTime = endCalendar.getTimeInMillis();

                                // Check if the current time is between the start and end time
                                if (currentTime >= classTime && currentTime <= classEndTime) {
                                    nextClassInfo = courseCode + " is ongoing!";
                                }
                            }
                        }

                    }
                }
            }

            if (nextClassTime == Long.MAX_VALUE) {
                runOnUiThread(() -> {
                    next_class_name.setTextColor(Color.parseColor("#ffffff"));
                    time_remaining.setTextColor(Color.parseColor("#ffffff"));
                    next_class_name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
                    time_remaining.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
                    next_class_name.setTypeface(next_class_name.getTypeface(), Typeface.BOLD);
                    time_remaining.setTypeface(time_remaining.getTypeface(), Typeface.BOLD);
                    next_class_name.setGravity(Gravity.CENTER);
                    time_remaining.setGravity(Gravity.CENTER);
                    next_class_name.setText("No upcoming classes");
                    time_remaining.setText("");
                });
                return;
            }

            final long finalNextClassTime = nextClassTime;
            final String finalNextClassInfo = nextClassInfo;

            // Use a Handler to update the remaining time periodically
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    long currentTime = System.currentTimeMillis();
                    long remainingTime = finalNextClassTime - currentTime;
                    if (remainingTime > 0) {
                        long hours = TimeUnit.MILLISECONDS.toHours(remainingTime);
                        long minutes = TimeUnit.MILLISECONDS.toMinutes(remainingTime) % 60;
                        long seconds = TimeUnit.MILLISECONDS.toSeconds(remainingTime) % 60;
                        String timeRemainingMessage = "Next class starts in: " + hours + ":" + minutes + ":" + seconds ;

                        next_class_name.setTextColor(Color.parseColor("#ffffff"));
                        time_remaining.setTextColor(Color.parseColor("#ffffff"));
                        next_class_name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
                        time_remaining.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
                        next_class_name.setTypeface(next_class_name.getTypeface(), Typeface.BOLD);
                        time_remaining.setTypeface(time_remaining.getTypeface(), Typeface.BOLD);
                        next_class_name.setGravity(Gravity.CENTER);
                        time_remaining.setGravity(Gravity.CENTER);
                        next_class_name.setText(finalNextClassInfo);
                        time_remaining.setText(timeRemainingMessage);

                        // Schedule the next update in 1 second
                        time_remaining.postDelayed(this, 1000);
                    } else {
                        next_class_name.setText("Class is starting now!");
                        time_remaining.setText("");
                    }
                }
            });


        } catch (Exception e) {
            Log.e("NextClassDebug", "Exception occurred: ", e);
            runOnUiThread(() -> {
                next_class_name.setTextColor(Color.parseColor("#ffffff"));
                time_remaining.setTextColor(Color.parseColor("#ffffff"));
                next_class_name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
                time_remaining.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
                next_class_name.setTypeface(next_class_name.getTypeface(), Typeface.BOLD);
                time_remaining.setTypeface(time_remaining.getTypeface(), Typeface.BOLD);
                next_class_name.setGravity(Gravity.CENTER);
                time_remaining.setGravity(Gravity.CENTER);
                next_class_name.setText("Error finding next class");
                time_remaining.setText("");
            });
        }

    }
    @SuppressLint("ScheduleExactAlarm")
    @RequiresPermission(Manifest.permission.SCHEDULE_EXACT_ALARM)
    private void scheduleNotification(long classTime) {
        long notificationTime = classTime - TimeUnit.MINUTES.toMillis(60); // 5 minutes before the class time

        // Create an Intent to trigger the notification
        Intent notificationIntent = new Intent(menu.this, NotificationReceiver.class);
        notificationIntent.putExtra("class_info", "Next class info here");  // Pass the class info to the receiver

        // Use PendingIntent to schedule the notification
        PendingIntent pendingIntent = PendingIntent.getBroadcast(menu.this, 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        // Get the AlarmManager system service
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        // Set the alarm
        if (alarmManager != null) {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, notificationTime, pendingIntent);
        }
    }
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Class Schedule Notifications";
            String description = "Notifications for upcoming classes";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel("class_schedule_channel", name, importance);
            channel.setDescription(description);

            // Register the channel with the system
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
    private String formatRoomName(String roomName) {
        if (roomName.startsWith("FUB-") || roomName.startsWith("AB3-")|| roomName.startsWith("AB1-")) {
            return roomName.split(" ")[0]; // Extract the building and room number part (e.g., FUB-501)
        } else {
            return "R-"+roomName.split(" ")[0].substring(0, 3); // Only take the first 3 characters for other room names
        }
    }
    private int getDayOfWeek(char day) {
        switch (day) {
            case 'M': return Calendar.MONDAY;
            case 'T': return Calendar.TUESDAY;
            case 'W': return Calendar.WEDNESDAY;
            case 'R': return Calendar.THURSDAY; // 'H' for Thursday
            case 'S': return Calendar.SUNDAY;
            default: return -1;
        }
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
                runOnUiThread(() -> Toast.makeText(menu.this, "Logout failed", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    // Redirect to login activity on successful logout
                    runOnUiThread(() -> {
                        Toast.makeText(menu.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(menu.this, login.class);
                        // Clear activity stack
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish(); // Finish the current activity
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(menu.this, "Logout failed", Toast.LENGTH_SHORT).show());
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
                runOnUiThread(() -> Toast.makeText(menu.this, "Failed to fetch profile", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        // Parse the JSON response
                        JSONObject jsonResponse = new JSONObject(response.body().string());

                        // Extract Name and ID
                        String studentId = jsonResponse.optString("StudentId");
                        String firstName = jsonResponse.optString("FirstName", "");
                        String lastName = jsonResponse.optString("LastName", "");
                        String studentName = (firstName).trim();

                        // Update UI on the main thread
                        runOnUiThread(() -> {
                            showNameBox.setText(studentName);  // Display Name
                            showIdBox.setText(studentId);  // Display ID
                        });

                    } catch (Exception e) {
                        runOnUiThread(() -> Toast.makeText(menu.this, "Error parsing data", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    runOnUiThread(() -> Toast.makeText(menu.this, "Unauthorized or Failed", Toast.LENGTH_SHORT).show());
                }
            }
        });
    }
}
