package com.example.ewuease;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.MediaScannerConnection;
import android.os.Bundle;
import android.os.Environment;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class custom_routine extends AppCompatActivity {
    private OkHttpClient client;
    Set<String> addedCourses = new HashSet<>();
    private TableLayout selectedCourseTable; // Reference to the table in the layout
    private Button confirmButton, showRoutineButton;
    private List<JSONObject> selectedCourses = new ArrayList<>(); // To store selected courses
    private List<String> occupiedTimeSlots = new ArrayList<>(); // To track occupied timeslots
    private List<JSONObject> offeredCourses = new ArrayList<>();
    private Map<String, List<JSONObject>> sectionCoursesMap = new HashMap<>();

    private CheckBox dayXTimeYCheckbox, dayYTimeXCheckbox;
    private TableLayout tableDayXTimeY, tableDayYTimeX;
    private  int selectedSemesterId;
    private HashMap<String, Integer> courseColors = new HashMap<>();
    AutoCompleteTextView courseSearchBar;

    private String[][] courseDetails = new String[7][5];
    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_custom_routine);

        Log.d("CustomRoutine", "onCreate() called");

        String sessionId = getIntent().getStringExtra("SessionID");
        if (sessionId == null) {
            Toast.makeText(this, "Session ID is missing!", Toast.LENGTH_SHORT).show();
            Log.e("CustomRoutine", "Session ID is missing");
            return;
        }
        Log.d("CustomRoutine", "Session ID received: " + sessionId);

        Spinner departmentSpinner = findViewById(R.id.department_spinner);
        Spinner semesterSpinner = findViewById(R.id.semester_spinner);
        courseSearchBar = findViewById(R.id.search_bar);
        Button confirmButton = findViewById(R.id.confirm_button);
        Button selectCourseButton = findViewById(R.id.select_course_button);
        CardView cardView2 = findViewById(R.id.cardView2);
        CardView cardView21 = findViewById(R.id.cardView21);
        CardView cardView5 = findViewById(R.id.cardView5);
        CardView cardView3 = findViewById(R.id.cardView3);
        CardView cardView4 = findViewById(R.id.cardView4);
        selectedCourseTable = findViewById(R.id.selected_course_table);
        showRoutineButton = findViewById(R.id.show_routine_button);
        dayXTimeYCheckbox = findViewById(R.id.checkbox_day_x_time_y);
        dayYTimeXCheckbox = findViewById(R.id.checkbox_day_y_time_x);
        tableDayXTimeY = findViewById(R.id.table_day_x_time_y);
        tableDayYTimeX = findViewById(R.id.table_day_y_time_x);
         tableDayXTimeY = findViewById(R.id.table_day_x_time_y);
         tableDayYTimeX = findViewById(R.id.table_day_y_time_x);
        Button saveRoutineButton1 = findViewById(R.id.save_routine_button1);
        Button saveRoutineButton2 = findViewById(R.id.save_routine_button2);

        courseSearchBar.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                // Check if the "X" icon was clicked
                if (event.getRawX() >= (courseSearchBar.getRight() - courseSearchBar.getCompoundDrawables()[2].getBounds().width())) {
                    // Reset the text in the search bar
                    courseSearchBar.setText("");
                    return true; // Consume the touch event
                }
            }
            return false; // Don't consume the touch event if it's not on the X icon
        });
        // Save Table 1
        saveRoutineButton1.setOnClickListener(v -> {
            // Generate a random number
            Random random = new Random();
            int randomNumber = random.nextInt(10000); // Adjust the range as needed (e.g., between 0 and 9999)
            saveTableAsImage(tableDayXTimeY, "Table_Day_X_Time_Y_" + randomNumber + ".png");
        });

// Save Table 2
        saveRoutineButton2.setOnClickListener(v -> {
            // Generate a random number
            Random random = new Random();
            int randomNumber = random.nextInt(10000); // Adjust the range as needed (e.g., between 0 and 9999)
            saveTableAsImage(tableDayYTimeX, "Table_Day_Y_Time_X_" + randomNumber + ".png");
        });


        client = new OkHttpClient();

        List<String> departmentNames = new ArrayList<>();
        List<Integer> departmentIds = new ArrayList<>();
        List<String> semesterNames = new ArrayList<>();
        List<Integer> semesterIds = new ArrayList<>();
        ImageView backButton = findViewById(R.id.back_button);

        // Set an OnClickListener for the back button
        backButton.setOnClickListener(v -> {
            // Handle back button press
            onBackPressed();  // This will simulate pressing the physical back button
        });
        ImageView infoButton = findViewById(R.id.info_button);

        // Set the onClick listener for the info button
        infoButton.setOnClickListener(v -> {
            // Show the info dialog when the button is clicked
            showInfoDialog();
        });

        for (int i = 0; i < 7; i++) {
            for (int j = 0; j < 5; j++) {
                courseDetails[i][j] = "";
            }
        }

        // Show Routine Button Click Listener
        // Show Routine Button Click Listener
        showRoutineButton.setOnClickListener(v -> {
//            resetCourseDetails();
            clearTableLayouts();
            resetCourseColors();
            if (dayXTimeYCheckbox.isChecked()) {
                // Populate the table with Day X Time Y format
                cardView3.setVisibility(View.VISIBLE);
                cardView4.setVisibility(View.GONE);
                populateDayXTimeYTable(courseDetails);  // Assuming courseDetails is your data to display
            } else if (dayYTimeXCheckbox.isChecked()) {
                // Populate the table with Day Y Time X format
                cardView3.setVisibility(View.GONE);
                cardView4.setVisibility(View.VISIBLE);
                populateDayYTimeXTable(courseDetails);  // Assuming courseDetails is your data to display
            } else {
                Toast.makeText(this, "Please select a routine type.", Toast.LENGTH_SHORT).show();
            }
        });

        dayXTimeYCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                dayYTimeXCheckbox.setChecked(false); // Uncheck the other checkbox
            }
        });

        dayYTimeXCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                dayXTimeYCheckbox.setChecked(false); // Uncheck the other checkbox
            }
        });

        Log.d("CustomRoutine", "Fetching departments...");
        // Fetch Departments
        fetchDepartments(sessionId, response -> runOnUiThread(() -> {
            Log.d("CustomRoutine", "Departments fetched successfully");
            try {
                for (int i = 0; i < response.length(); i++) {
                    JSONObject obj = response.getJSONObject(i);
                    departmentNames.add(obj.getString("AcademicDepartmentName"));
                    departmentIds.add(obj.getInt("AcademicDepartmentId"));
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item, departmentNames);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                departmentSpinner.setAdapter(adapter);
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(this, "Error parsing department data.", Toast.LENGTH_SHORT).show();
            }
        }), error -> runOnUiThread(() -> Toast.makeText(this, "Failed to fetch departments.", Toast.LENGTH_SHORT).show()));

        Log.d("CustomRoutine", "Fetching semesters...");
        // Fetch Semesters
        fetchSemesters(sessionId, response -> runOnUiThread(() -> {
            Log.d("CustomRoutine", "Semesters fetched successfully");
            try {
                for (int i = 0; i < response.length(); i++) {
                    JSONObject obj = response.getJSONObject(i);
                    semesterNames.add(obj.getString("SemesterName"));
                    semesterIds.add(obj.getInt("SemesterId"));
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item, semesterNames);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                semesterSpinner.setAdapter(adapter);
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(this, "Error parsing semester data.", Toast.LENGTH_SHORT).show();
            }
        }), error -> runOnUiThread(() -> Toast.makeText(this, "Failed to fetch semesters.", Toast.LENGTH_SHORT).show()));

        confirmButton.setOnClickListener(v -> {
            Log.d("CustomRoutine", "Confirm button clicked");
            if (departmentSpinner.getSelectedItemPosition() < 0 || semesterSpinner.getSelectedItemPosition() < 0) {
                Toast.makeText(this, "Please select a department and semester.", Toast.LENGTH_SHORT).show();
                return;
            }

            int selectedDepartmentId = departmentIds.get(departmentSpinner.getSelectedItemPosition());
            selectedSemesterId = semesterIds.get(semesterSpinner.getSelectedItemPosition());

            Log.d("CustomRoutine", "Selected department ID: " + selectedDepartmentId + ", selected semester ID: " + selectedSemesterId);

            Log.d("CustomRoutine", "Fetching offered courses...");
            fetchOfferedCourses(sessionId, selectedDepartmentId, selectedSemesterId, response -> runOnUiThread(() -> {
                Log.d("CustomRoutine", "Courses fetched successfully");
                try {
                    List<String> courses = new ArrayList<>();
                    sectionCoursesMap.clear();
                    for (int i = 0; i < response.length(); i++) {
                        JSONObject obj = response.getJSONObject(i);
                        String courseCode = obj.getString("CourseCode");
                        String sectionName = obj.optString("SectionName", "N/A");
                        String roomName = obj.optString("RoomCode", "N/A");
                        roomName = formatRoomName(roomName);
                        sectionCoursesMap.putIfAbsent(sectionName, new ArrayList<>());
                        sectionCoursesMap.get(sectionName).add(obj);
                        String timeSlotName = obj.optString("TimeSlotName", "N/A");
                        courses.add(courseCode + " (" + sectionName + ") " + timeSlotName);
                    }
                    Toast.makeText(this, "You can Add Course now!", Toast.LENGTH_SHORT).show();

                    // Show the CardView

                    cardView21.setVisibility(View.VISIBLE);
                    cardView2.setVisibility(View.VISIBLE);
                    cardView5.setVisibility(View.VISIBLE);


                    ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.dropdown_item, courses);
                    courseSearchBar.setAdapter(null);
                    courseSearchBar.setAdapter(adapter);
                } catch (JSONException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Error parsing course data.", Toast.LENGTH_SHORT).show();
                }
            }), error -> runOnUiThread(() -> Toast.makeText(this, "Failed to fetch courses.", Toast.LENGTH_SHORT).show()));
        });

        selectCourseButton.setOnClickListener(v -> {
            Log.d("CustomRoutine", "Select course button clicked");

            String selectedCourseText = courseSearchBar.getText().toString();
            if (selectedCourseText.isEmpty()) {
                Toast.makeText(this, "Please select a course.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Find the selected course from the fetched courses
            JSONObject selectedCourse = findCourseByText(selectedCourseText);
            if (selectedCourse != null) {
                // Get a unique identifier for the course, for example, CourseCode + SectionName
                String courseIdentifier = selectedCourse.optString("CourseCode") + "-" + selectedCourse.optString("SectionName");

                // Check if the course is already added
//                if (addedCourses.contains(courseIdentifier)) {
//                    Toast.makeText(this, "This course has already been added.", Toast.LENGTH_SHORT).show();
//                } else {
//                    // Add to the table and mark as added
//
//                    addCourseToTable(selectedCourse);
//                    addedCourses.add(courseIdentifier); // Mark the course as added
//                }
                addCourseToTable(selectedCourse);
            } else {
                Toast.makeText(this, "Course not found.", Toast.LENGTH_SHORT).show();
            }
        });


    }
    private void resetCourseDetails() {
        for (int i = 0; i < courseDetails.length; i++) {
            for (int j = 0; j < courseDetails[i].length; j++) {
                courseDetails[i][j] = "";  // Clear the course details
            }
        }
    }
    private void removeAcourseFromCourseDetails() {
        for (int i = 0; i < courseDetails.length; i++) {
            for (int j = 0; j < courseDetails[i].length; j++) {
                courseDetails[i][j] = "";  // Clear the course details
            }
        }
    }
    private void clearTableLayouts() {
        tableDayXTimeY.removeAllViews();  // Clears all views from tableDayXTimeY
        tableDayYTimeX.removeAllViews();  // Clears all views from tableDayYTimeX
    }
    private void resetCourseColors() {
        courseColors.clear();  // Clear the map of course colors
    }
    private JSONObject findCourseByText(String courseText) {
        // Search for the selected course in the fetched list
        for (JSONObject course : offeredCourses) {
            String courseCode = course.optString("CourseCode", "N/A");
            String sectionName = course.optString("SectionName", "N/A");
            String timeSlotName = course.optString("TimeSlotName", "N/A");
            if ((courseCode + " (" + sectionName + ") " +timeSlotName ).equals(courseText)) {
                return course;
            }
        }
        return null;  // Course not found
    }

    private void fetchDepartments(String sessionId, OnResponseListener listener, OnErrorListener errorListener) {
        String url = "https://portal.ewubd.edu/api/utility/GetAllAcademicDepartments";
        makeRequest(url, sessionId, listener, errorListener);
    }

    private void fetchSemesters(String sessionId, OnResponseListener listener, OnErrorListener errorListener) {
        String url = "https://portal.ewubd.edu/api/utility/GetSemesterForDropDown";
        makeRequest(url, sessionId, listener, errorListener);
    }

    private void fetchOfferedCourses(String sessionId, int deptId, int semesterId, OnResponseListener listener, OnErrorListener errorListener) {
        String url = "https://portal.ewubd.edu/api/utility/GetAllOfferedCourses?deptid=" + deptId + "&semesterid=" + semesterId;
        makeRequest(url, sessionId, response -> {
            // Save fetched courses for later use
            offeredCourses.clear();
            for (int i = 0; i < response.length(); i++) {
                offeredCourses.add(response.optJSONObject(i));
            }
            listener.onResponse(response);  // Pass the response to the listener
        }, errorListener);
    }
    private void saveTableAsImage(TableLayout tableLayout, String fileName) {
        // Measure and create the Bitmap
        tableLayout.setDrawingCacheEnabled(true);
        tableLayout.buildDrawingCache();
        Bitmap bitmap = Bitmap.createBitmap(tableLayout.getWidth(), tableLayout.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        tableLayout.draw(canvas);

        // Generate a unique file name using the current date and time
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String uniqueFileName = fileName + "_" + timestamp + ".png";

        // Save Bitmap to public Pictures directory
        File directory = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "SavedTables");
        if (!directory.exists()) {
            directory.mkdirs();
        }

        File file = new File(directory, uniqueFileName);
        try (FileOutputStream outputStream = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);
            outputStream.flush();

            // Notify the media scanner to make the image available in the gallery
            MediaScannerConnection.scanFile(this, new String[]{file.getAbsolutePath()}, null, (path, uri) -> {
                Toast.makeText(this, "Saved: " + path, Toast.LENGTH_SHORT).show();
            });
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show();
        }

        // Disable drawing cache
        tableLayout.setDrawingCacheEnabled(false);
    }
    private void makeRequest(String url, String sessionId, OnResponseListener listener, OnErrorListener errorListener) {
        Log.d("CustomRoutine", "Making request to: " + url);
        Request request = new Request.Builder()
                .url(url)
                .header("cookie", "ASP.NET_SessionId=" + sessionId)
                .header("referer", "https://portal.ewubd.edu/Home/OfferedCoursesStudent")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e("CustomRoutine", "Request failed: " + e.getMessage());
                errorListener.onError(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                Log.d("CustomRoutine", "Response received, code: " + response.code());
                if (response.isSuccessful()) {
                    try {



                        JSONArray jsonArray = new JSONArray(response.body().string());
                        listener.onResponse(jsonArray);


                    } catch (JSONException e) {
                        Log.e("CustomRoutine", "Error parsing JSON response: " + e.getMessage());
                        errorListener.onError(e);
                    }
                } else {
                    errorListener.onError(new IOException("Unexpected code: " + response.code()));
                }
            }
        });
    }

    interface OnResponseListener {
        void onResponse(JSONArray response);
    }

    interface OnErrorListener {
        void onError(Exception error);
    }

    @SuppressLint("ResourceType")
    private void addCourseToTable(JSONObject course) {

        String courseCode = course.optString("CourseCode", "N/A");
        String sectionName = course.optString("SectionName", "N/A");
        String roomName = course.optString("RoomCode", "N/A");
        Log.e("Room", "Room Name: " + roomName);
        roomName = formatRoomName(roomName);
        String timeSlotName = course.optString("TimeSlotName", "N/A");

        // Filter courses by both section name and course code
        List<JSONObject> coursesInSection = sectionCoursesMap.get(sectionName);
        if (coursesInSection == null || coursesInSection.isEmpty()) {
            Toast.makeText(this, "No courses available for this section.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Filter for the same section and course code
        List<JSONObject> filteredCourses = new ArrayList<>();
        for (JSONObject c : coursesInSection) {
            if (c.optString("CourseCode", "N/A").equals(courseCode)) {
                filteredCourses.add(c);
            }
        }

        if (filteredCourses.isEmpty()) {
            Toast.makeText(this, "No matching courses found for this section and course.", Toast.LENGTH_SHORT).show();
            return;
        }


        // Check for time collisions
// Check for time collisions
        // Check for already existing course and time collisions
        // Check for already existing course and time collisions
        for (JSONObject c : filteredCourses) {
            String cTimeSlot = c.optString("TimeSlotName", "N/A");
            String cCourseCode = c.optString("CourseCode", "N/A"); // Existing course code (to show in conflict)
            String cSectionName = c.optString("SectionName", "N/A"); // Existing section name
            // Extract the days and times from the time slot
            String[] timeDetails = extractDaysAndTime(cTimeSlot);
            String[] days = timeDetails[0].split(", ");
            String courseTime = timeDetails[1];

            // Check for each day of the selected course
            for (String day : days) {
                // Compare with each occupied time slot
                for (String occupiedTimeSlot : occupiedTimeSlots) {
                    // Extract the days and time from the occupied time slot
                    String[] occupiedTimeDetails = extractDaysAndTime(occupiedTimeSlot);
                    String[] occupiedDays = occupiedTimeDetails[0].split(", ");
                    String occupiedCourseTime = occupiedTimeDetails[1];

                    // Check for time overlap (same day and overlapping time)
                    for (int row = 0; row < courseDetails.length; row++) {
                        for (int col = 0; col < courseDetails[row].length; col++) {
                            // Check if the course already exists in the courseDetails array
                            if (courseDetails[row][col] != null && courseDetails[row][col].contains(cCourseCode)) {
                                // This is the conflicting course that is already added
                                Toast.makeText(this, "Course Already Added: " + courseDetails[row][col], Toast.LENGTH_SHORT).show();
                                return;
                            }
                        }
                    }

                    // Check for time collision
                    if (hasTimeConflict(courseTime, occupiedCourseTime) && arrayContains(occupiedDays, day)) {
                        // Show the conflicting course code in the toast (from the already added course)
                        Toast.makeText(this, "Time collision detected " + cCourseCode + " (" + cSectionName + ")", Toast.LENGTH_SHORT).show();
                        return;
                    }
                }
            }
        }





        // Add all matching courses to the table and mark time slots as occupied
        for (JSONObject c : filteredCourses) {
            String cTimeSlot = c.optString("TimeSlotName", "N/A");
            occupiedTimeSlots.add(cTimeSlot);

            // Add the course to the table row
            TableRow row = new TableRow(this);
            row.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT));
            row.setGravity(Gravity.CENTER);

            // Add course details to the row
            TextView courseText = new TextView(this);
            //if c.optString("CourseCode", "N/A") has  has "Lab" in it then , c.optString("CourseCode", "N/A")+"Lab" else c.optString("CourseCode", "N/A")

// Use courseCode as needed

            courseText.setText(c.optString("CourseCode", "N/A"));
            courseText.setPadding(8, 8, 8, 8);
            courseText.setTextColor(Color.BLACK);
            courseText.setGravity(Gravity.CENTER);
            row.addView(courseText);

            TextView sectionText = new TextView(this);
            sectionText.setText(c.optString("SectionName", "N/A"));
            sectionText.setPadding(8, 8, 8, 8);
            sectionText.setTextColor(Color.BLACK);
            sectionText.setGravity(Gravity.CENTER);
            row.addView(sectionText);

            TextView timeSlotText = new TextView(this);
            timeSlotText.setText(cTimeSlot.replace("-", "\n"));
            timeSlotText.setPadding(8, 8, 8, 8);
            timeSlotText.setTextColor(Color.BLACK);
            timeSlotText.setGravity(Gravity.CENTER);
            row.addView(timeSlotText);

            TextView roomText = new TextView(this);
            String specificRoomName = c.optString("RoomCode", "N/A");
            roomText.setText(formatRoomName(specificRoomName));
            roomText.setPadding(8, 8, 8, 8);
            roomText.setTextColor(Color.BLACK);
            roomText.setGravity(Gravity.CENTER); // Center the text
            row.addView(roomText);

            // Remove button for course removal
            Button removeButton = new Button(this);
            removeButton.setText("X");
            removeButton.setTextSize(10); // Set text size to 10sp
            removeButton.setBackgroundResource(R.drawable.remove_button_rounded);
            removeButton.setTextColor(Color.WHITE); // Set text color
            removeButton.setGravity(Gravity.CENTER); // Center the button text

            // Set width and height to make the button smaller
            TableRow.LayoutParams params = new TableRow.LayoutParams(80, 80); // Width and height in pixels
            removeButton.setLayoutParams(params);

            // Reduce padding to ensure the button looks compact
            removeButton.setPadding(0, 0, 0, 0);

            // Add click listener for removal
            removeButton.setOnClickListener(v -> removeSectionCourses(sectionName, courseCode));
            row.addView(removeButton);
            courseSearchBar.setText("");

            selectedCourseTable.addView(row);


            // Initialize the course details array


            // Extract days and times from the time slot name
            String[] timeDetails = extractDaysAndTime(cTimeSlot);
            String[] days = timeDetails[0].split(", ");
            for (String day : days) {
                int rowIndex = -1;
                int columnIndex = -1;

                // Determine the row index based on the time slot (mapping to times)
                if (selectedSemesterId >= 133 && selectedSemesterId <= 135) {
                    if (timeDetails[1].contains("8:00")) rowIndex = 0;
                    if (timeDetails[1].contains("9:25")) rowIndex = 1;
                    if (timeDetails[1].contains("10:50")) rowIndex = 2;
                    if (timeDetails[1].contains("12:15")) rowIndex = 3;
                    if (timeDetails[1].contains("1:40")) rowIndex = 4;
                    if (timeDetails[1].contains("3:05")) rowIndex = 5;
                    if (timeDetails[1].contains("4:30")) rowIndex = 6;
                } else {
                    if (timeDetails[1].contains("8:00")) rowIndex = 0;
                    if (timeDetails[1].contains("8:30")) rowIndex = 0;
                    if (timeDetails[1].contains("10:10")) rowIndex = 1;
                    if (timeDetails[1].contains("11:50")) rowIndex = 2;
                    if (timeDetails[1].contains("1:30")) rowIndex = 3;
                    if (timeDetails[1].contains("3:10")) rowIndex = 4;
                    if (timeDetails[1].contains("4:50")) rowIndex = 5;
                    if (timeDetails[1].contains("6:20")) rowIndex = 6;
                }

                // Determine the column index based on the day
                switch (day) {
                    case "Sunday":
                        columnIndex = 0;
                        break;
                    case "Monday":
                        columnIndex = 1;
                        break;
                    case "Tuesday":
                        columnIndex = 2;
                        break;
                    case "Wednesday":
                        columnIndex = 3;
                        break;
                    case "Thursday":
                        columnIndex = 4;
                        break;
                }

                // Place the course details in the correct cell
                if (rowIndex != -1 && columnIndex != -1) {
                    String ccode ;
                    if (!specificRoomName.contains("Lab")) {
                        ccode = c.optString("CourseCode", "N/A");
                    }else {
                        ccode = c.optString("CourseCode", "N/A")+" Lab";
                    }
                    courseDetails[rowIndex][columnIndex] = ccode + "(" + c.optString("SectionName", "N/A") + ")" + "\n\n" + formatRoomName(specificRoomName);
                    Log.d("CustomRoutine", "Assigning to courseDetails[" + rowIndex + "][" + columnIndex + "]: " + c.optString("CourseCode", "N/A") +" "+ day+" "+timeDetails[1]+" "+"(" + c.optString("SectionName", "N/A")  + ")" + " " + formatRoomName(specificRoomName));


                }
            }
        }
    }
    private boolean hasTimeConflict(String courseTime, String occupiedTime) {
        // You can add more complex logic here if needed, for now let's assume time conflicts when the time range overlaps
        return courseTime.equals(occupiedTime);
    }

    // Helper method to check if the day is in the occupied days
    private boolean arrayContains(String[] array, String day) {
        for (String s : array) {
            if (s.equals(day)) {
                return true;
            }
        }
        return false;
    }
    private void populateDayXTimeYTable(String[][] courses) {
        tableDayXTimeY.removeAllViews();

        // Add Header Row
        TableRow headerRow = new TableRow(this);
        headerRow.addView(createTextView("\nTime/Day\n", Color.parseColor("#2f2f2f")));
        for (String day : new String[]{"\nSunday\n", "\nMonday\n", "\nTuesday\n", "\nWednesday\n", "\nThursday\n"}) {
            headerRow.addView(createTextView(day, Color.parseColor("#2f2f2f")));
        }
        tableDayXTimeY.addView(headerRow);

        // Define Time Slots
        String[] timeSlots;
        String selectedSemesterIdString = String.valueOf(selectedSemesterId);
        // Example of your selectedSemesterId
        int selectedSemesterId = Integer.parseInt(selectedSemesterIdString); // Convert to int
        if (selectedSemesterId >= 133 && selectedSemesterId <= 135) {
            timeSlots = new String[]{
                    "08:00AM - 09:15AM \n\n- 10:00AM",
                    "\n09:25AM - 10:40AM\n",
                    "10:50AM - 12:05PM \n\n- 12:50PM",
                    "\n12:15PM - 01:30PM\n",
                    "01:40PM - 02:55PM \n\n- 03:40PM",
                    "\n03:05PM - 04:20PM\n",
                    "04:30PM - 05:45PM \n\n- 06:30PM"
            };
        }else{
            timeSlots = new String[]{
                    "08:00AM -\n08:30AM - 10:00AM\n",
                    "\n10:10AM - 11:40AM\n",
                    "\n11:50AM - 01:20PM\n",
                    "\n1:30PM - 03:00PM\n",
                    "\n03:10PM - 04:40PM\n",
                    "\n4:50PM - 06:20PM\n"
            };
        }


        // Populate Rows
        for (int i = 0; i < timeSlots.length; i++) {
            TableRow row = new TableRow(this);

            // Add Time Slot Column
            row.addView(createTextView(timeSlots[i], Color.parseColor("#2f2f2f")));

            // Add Course Details Columns
            for (int j = 0; j < 5; j++) {
                String courseDetail = courses[i][j];
                TextView cell;

                if (courseDetail == null || courseDetail.isEmpty()) {
                    // Empty cell
                    cell = createTextView("\n\n", Color.WHITE);
                } else {
                    // Non-empty cell
                    String courseCode = extractCourseCode(courseDetail);
                    String baseCourseCode = courseCode.contains("Lab") ? courseCode.replace(" Lab", "") : courseCode;

                    // Check if the color is already assigned to the base course code
                    if (!courseColors.containsKey(baseCourseCode)) {
                        Random rand = new Random();

                        // Generate colors by limiting the random range to between 100 and 200 for each RGB channel
                        int red = 100 + rand.nextInt(101);   // Red (100 to 200)
                        int green = 100 + rand.nextInt(101); // Green (100 to 200)
                        int blue = 100 + rand.nextInt(101);  // Blue (100 to 200)

                        // Combine the values to create the color
                        int color = Color.rgb(red, green, blue);

                        // Store the generated color for the base course code
                        courseColors.put(baseCourseCode, color);
                    }

                    // Create the cell with background color using the assigned color
                    cell = createTextView(courseDetail, courseColors.get(baseCourseCode));
                }

                // Add cell to the row
                row.addView(cell);
            }

            // Add row to the table
            tableDayXTimeY.addView(row);
        }
    }




    private void populateDayYTimeXTable(String[][] courses) {
        tableDayYTimeX.removeAllViews();

        // Add Header Row
        TableRow headerRow = new TableRow(this);
        headerRow.addView(createTextView("\n\nDay/Time\n", Color.parseColor("#2f2f2f")));


        String[] timeSlots;
        String selectedSemesterIdString = String.valueOf(selectedSemesterId);
        // Example of your selectedSemesterId
        int selectedSemesterId = Integer.parseInt(selectedSemesterIdString); // Convert to int
        if (selectedSemesterId >= 133 && selectedSemesterId <= 135) {
            timeSlots = new String[] {"08:00AM - 09:15AM", "09:25AM - 10:40AM", "10:50AM - 12:05PM", "12:15PM - 01:30PM", "01:40PM - 02:55PM", "03:05PM - 04:20PM", "04:30PM - 05:45PM"};
        }else{
            timeSlots = new String[]{
                    "08:00AM -\n08:30AM - 10:00AM",
                    "\n10:10AM - 11:40AM",
                    "\n11:50AM - 01:20PM",
                    "\n1:30PM - 03:00PM",
                    "\n03:10PM - 04:40PM",
                    "\n4:50PM - 06:20PM"
            };
        }

//        String[] timeSlots = {"08:00 - 09:15", "09:25 - 10:40", "10:50 - 12:05", "12:15 - 01:30", "01:40 - 02:55", "03:05 - 04:20", "04:30 - 05:45"};
        for (String timeSlot : timeSlots) {
            headerRow.addView(createTextView("\n" + timeSlot + "\n", Color.parseColor("#2f2f2f")));
        }
        tableDayYTimeX.addView(headerRow);

        // Add Table Rows for Each Day
        for (int i = 0; i < 5; i++) {  // Iterate through days (Sunday - Thursday)
            TableRow row = new TableRow(this);
            row.addView(createTextView("\n" + getDayName(i) + "\n", Color.parseColor("#2f2f2f")));  // Add Day name (\nSunday\n, etc.)

            for (int j = 0; j < 7; j++) {  // Iterate through time slots
                String courseDetail = courses[j][i];
                TextView cell;

                if (courseDetail == null || courseDetail.isEmpty()) {
                    // Set empty cells to contain three newlines
                    courseDetail = "\n\n";
                    cell = createTextView(courseDetail, Color.WHITE);
                    cell.setTypeface(null, Typeface.BOLD);
                } else {
                    // Non-empty course
                    String courseCode = extractCourseCode(courseDetail);
                    String baseCourseCode = courseCode.contains("Lab") ? courseCode.replace(" Lab", "") : courseCode;

                    // Check if the color is already assigned to the base course code
                    if (!courseColors.containsKey(baseCourseCode)) {
                        Random rand = new Random();

                        // Generate colors by limiting the random range to between 100 and 200 for each RGB channel
                        int red = 100 + rand.nextInt(101);   // Red (100 to 200)
                        int green = 100 + rand.nextInt(101); // Green (100 to 200)
                        int blue = 100 + rand.nextInt(101);  // Blue (100 to 200)

                        // Combine the values to create the color
                        int color = Color.rgb(red, green, blue);

                        // Store the generated color for the base course code
                        courseColors.put(baseCourseCode, color);
                    }

                    // Create the cell with the assigned color
                    cell = createTextView(courseDetail, courseColors.get(baseCourseCode));
                }

                // Add cell to the row
                row.addView(cell);
            }

            // Add row to the table
            tableDayYTimeX.addView(row);
        }
    }



    private void removeSectionCourses(String sectionName, String courseCode) {
        List<JSONObject> coursesInSection = sectionCoursesMap.get(sectionName);
        if (coursesInSection == null || coursesInSection.isEmpty()) return;

        // Remove all rows and occupied time slots for the specific course
        for (JSONObject course : coursesInSection) {
            if (course.optString("CourseCode", "N/A").equals(courseCode)) {
                String timeSlotName = course.optString("TimeSlotName", "N/A");
                occupiedTimeSlots.remove(timeSlotName);

                // Also remove the course from the addedCourses set
                String courseIdentifier = course.optString("CourseCode") + "-" + course.optString("SectionName");
                addedCourses.remove(courseIdentifier); // Remove from the set

                // Find the corresponding row and column in the courseDetails array
                removeCourseFromDetails(courseCode, sectionName);
            }
        }

        // Remove rows from the table
        for (int i = 0; i < selectedCourseTable.getChildCount(); i++) {
            TableRow row = (TableRow) selectedCourseTable.getChildAt(i);
            TextView sectionText = (TextView) row.getChildAt(1);
            TextView courseText = (TextView) row.getChildAt(0);
            if (sectionText.getText().toString().equals(sectionName) &&
                    courseText.getText().toString().equals(courseCode)) {
                selectedCourseTable.removeViewAt(i);
                i--;
            }
        }
    }

    // Helper method to remove the course from courseDetails array
    private void removeCourseFromDetails(String courseCode, String sectionName) {
        for (int row = 0; row < courseDetails.length; row++) {
            for (int col = 0; col < courseDetails[row].length; col++) {
                if (courseDetails[row][col] != null && courseDetails[row][col].contains(courseCode)) {
                    // Reset the corresponding entry to null or an empty string
                    courseDetails[row][col] = null;  // Or "" if you prefer
                }
            }
        }
    }



    private String[] extractDaysAndTime(String timeSlotName) {
        String daysPart = timeSlotName.split(" ")[0];
        String timePart = timeSlotName.split(" ")[1];

        ArrayList<String> days = new ArrayList<>();
        if (daysPart.contains("S")) days.add("Sunday");
        if (daysPart.contains("M")) days.add("Monday");
        if (daysPart.contains("T")) days.add("Tuesday");
        if (daysPart.contains("W")) days.add("Wednesday");
        if (daysPart.contains("R")) days.add("Thursday");


        String dayString = String.join(", ", days);
        return new String[]{dayString, timePart};
    }

    private String extractCourseCode(String cellText) {
        // Extract course code from a string like "CS101(Section1)" or "Lab"
        if (cellText != null && !cellText.isEmpty()) {
            String[] parts = cellText.split("\n");
            return parts[0]; // Return course code part
        }
        return "";
    }
    private String formatRoomName(String roomName) {
        // Handle null or empty strings
        if (roomName == null || roomName.isEmpty()) {
            return ""; // Or some default value
        }

        // Handle cases where the name starts with "FUB-" or "AB3-"
        if (roomName.startsWith("FUB-") || roomName.startsWith("AB3-")|| roomName.startsWith("AB1-")) {
            String[] parts = roomName.split(" ");
            return parts.length > 0 ? parts[0] : ""; // Safely access the first part
        } else {
            String[] parts = roomName.split(" ");
            if (parts.length > 0) {
                // Take the first part and extract up to the first 3 characters
                String firstPart = parts[0];
                return "R-"+ (firstPart.length() >= 3 ? firstPart.substring(0, 3) : firstPart);
            }
        }

        return ""; // Default return in case of unexpected input
    }


    private TextView createTextView(String text, int color) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setPadding(10, 10, 10, 10);  // Optional: Add padding if needed

        // Set text color to white
        textView.setTextColor(Color.WHITE);

        // Set text size and make it bold
        textView.setTextSize(16);  // You can increase this value to make the font bigger
        textView.setTypeface(null, Typeface.BOLD);

        // Set background color
        textView.setBackgroundColor(color);

        textView.setGravity(Gravity.CENTER);  // Center the text horizontally and vertically
        textView.setLayoutParams(new TableRow.LayoutParams(
                TableRow.LayoutParams.MATCH_PARENT,
                TableRow.LayoutParams.WRAP_CONTENT));
        return textView;
    }



    private String getDayName(int index) {
        switch (index) {
            case 0: return "Sunday";
            case 1: return "Monday";
            case 2: return "Tuesday";
            case 3: return "Wednesday";
            case 4: return "Thursday";
            default: return "";
        }
    }
    private void showInfoDialog() {
        // Define the new message text
        String fullText = "Easily plan and organize your course combinations with our Custom Course Routine feature. This tool is designed to help you simplify the advising process by allowing you to experiment with different course combinations and find the one that suits your schedule best.\n\n" +
                "Why Use This Feature?\n" +
                "Advising can be overwhelming with so many course options to choose from. It’s easy to lose track of combinations while trying to optimize your routine.\n\n" +
                "Our feature helps you:\n" +
                "Save time and effort by visualizing your schedule.\n" +
                "Compare multiple course combinations.\n" +
                "Prepare the best routine for your upcoming semester.\n\n" +
                "Say goodbye to the hassle of course advising. Use this feature to design your perfect routine and make your advising experience smoother and more efficient!";

        // Create a SpannableString to allow text color formatting
        SpannableString spannableString = new SpannableString(fullText);
        spannableString.setSpan(new ForegroundColorSpan(Color.BLACK), 0, fullText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        // Optional: Apply color formatting to certain parts of the message
        // Example: Highlight the "Why Use This Feature?" section in a different color
        String featureSection = "Why Use This Feature?";
        int start = fullText.indexOf(featureSection);
        int end = start + featureSection.length();
        spannableString.setSpan(new ForegroundColorSpan(Color.RED), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        // Create the dialog title
        TextView titleView = new TextView(this);
        titleView.setText("\nCustom Course Routine");
        titleView.setTextColor(Color.BLACK);
        titleView.setTextSize(20f);
        titleView.setTypeface(null, Typeface.BOLD);
        titleView.setGravity(Gravity.CENTER); // Center the title

        // Build the dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setCustomTitle(titleView) // Use custom title
                .setMessage(spannableString)  // Set the formatted message
                .setPositiveButton("Got It!", null); // Action for positive button

        // Create and show the dialog
        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawableResource(R.drawable.dialog_rounded_border);  // Apply rounded corner to the dialog window
        dialog.show();
    }


}
