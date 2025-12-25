package com.example.ewuease;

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
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Random;

public class my_routine extends AppCompatActivity {

    private Spinner semesterSpinner;
    private Button confirmButton, showRoutineButton;
    private String sessionId;
    private String selectedSemesterId;
    private String courseCode ;
    private String sectionName ;
    private String shortName ;
    private String roomName;
    private String timeSlotName ;
    private ArrayList<String> semesterIds;
    private String[][] courseDetails = new String[7][5];
    private HashMap<String, Integer> courseColors = new HashMap<>();


    private CheckBox dayXTimeYCheckbox, dayYTimeXCheckbox;
    private TableLayout tableDayXTimeY, tableDayYTimeX;
    private CardView cardView2 ;
    private CardView cardView3 ;
    private CardView cardView4 ;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_routine);

        // Initialize Views
        semesterSpinner = findViewById(R.id.semester_spinner);
        confirmButton = findViewById(R.id.confirm_button);
        showRoutineButton = findViewById(R.id.show_routine_button);
        dayXTimeYCheckbox = findViewById(R.id.checkbox_day_x_time_y);
        dayYTimeXCheckbox = findViewById(R.id.checkbox_day_y_time_x);
        tableDayXTimeY = findViewById(R.id.table_day_x_time_y);
        tableDayYTimeX = findViewById(R.id.table_day_y_time_x);
        cardView2 = findViewById(R.id.cardView2);
        cardView3 = findViewById(R.id.cardView3);
        cardView4 = findViewById(R.id.cardView4);


        // Initialize RecyclerView

        // Get session ID from intent
        sessionId = getIntent().getStringExtra("SessionID");
        semesterIds = new ArrayList<>();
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

        // Fetch Semester List
        if (sessionId != null) {
            fetchSemesterList();
        } else {
            Toast.makeText(this, "Session ID is missing!", Toast.LENGTH_SHORT).show();
        }

        // Confirm Button Click Listener
        confirmButton.setOnClickListener(v -> {
            if (selectedSemesterId != null) {
                Log.d("ConfirmButton", "Selected Semester ID: " + selectedSemesterId);
                fetchSchedule(selectedSemesterId);

            } else {
                Toast.makeText(this, "Please select a semester.", Toast.LENGTH_SHORT).show();
            }
        });

        // Show Routine Button Click Listener
        showRoutineButton.setOnClickListener(v -> {

            // Reset course details
//            resetCourseDetails();

            // Reset colors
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

        // Dropdown Item Selected Listener
        semesterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedSemesterId = semesterIds.get(position);
                Log.d("SelectedSemester", "Selected Semester ID: " + selectedSemesterId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedSemesterId = null;
            }
        });
        TableLayout tableDayXTimeY = findViewById(R.id.table_day_x_time_y);
        TableLayout tableDayYTimeX = findViewById(R.id.table_day_y_time_x);
        Button saveRoutineButton1 = findViewById(R.id.save_routine_button1);
        Button saveRoutineButton2 = findViewById(R.id.save_routine_button2);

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
    }
    private void resetCourseDetails() {
        for (int i = 0; i < courseDetails.length; i++) {
            for (int j = 0; j < courseDetails[i].length; j++) {
                courseDetails[i][j] = "";  // Clear the course details
            }
        }
    }

    // Method to reset course colors
    private void resetCourseColors() {
        courseColors.clear();  // Clear the map of course colors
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


    private void fetchSemesterList() {
        String url = "https://portal.ewubd.edu/api/utility/GetSemesterForDropDown";
        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
                .url(url)
                .header("Cookie", "ASP.NET_SessionId=" + sessionId)
                .header("Referer", "https://portal.ewubd.edu/Home/ClassSchedule")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(my_routine.this, "Failed to fetch semesters.", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    try {
                        JSONArray responseArray = new JSONArray(response.body().string());
                        ArrayList<String> semesterNames = new ArrayList<>();
                        semesterIds.clear();
                        for (int i = 0; i < responseArray.length(); i++) {
                            JSONObject semester = responseArray.getJSONObject(i);
                            semesterNames.add(semester.getString("SemesterName"));
                            semesterIds.add(semester.getString("SemesterId"));
                        }

                        runOnUiThread(() -> {
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(my_routine.this, R.layout.spinner_item, semesterNames);
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            semesterSpinner.setAdapter(adapter);
                        });

                    } catch (Exception e) {
                        e.printStackTrace();
                        runOnUiThread(() -> Toast.makeText(my_routine.this, "Error parsing semesters.", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    runOnUiThread(() -> Toast.makeText(my_routine.this, "Failed to fetch semesters.", Toast.LENGTH_SHORT).show());
                }
            }
        });
    }
    private void fetchSchedule(String semesterId) {
        String url = "https://portal.ewubd.edu/api/Advising/GetSemesterStudentWiseAdvisingCourseListStudent/" + semesterId;
        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
                .url(url)
                .header("Cookie", "ASP.NET_SessionId=" + sessionId)
                .header("Referer", "https://portal.ewubd.edu/Home/ClassSchedule")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(my_routine.this, "Failed to fetch schedule.", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    try {
                        String responseBody = response.body().string();
                        JSONArray jsonArray = new JSONArray(responseBody);

                        // Clear previous course details
                        for (int i = 0; i < 7; i++) {
                            for (int j = 0; j < 5; j++) {
                                courseDetails[i][j] = "";
                            }
                        }

                        // Process each course
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject course = jsonArray.getJSONObject(i);

                            // Check DropStatus and WithDrawStatus
                            String dropStatus = course.optString("DropStatus", "No");
                            String withdrawStatus = course.optString("WithDrawStatus", "No");

                            if ("Yes".equalsIgnoreCase(dropStatus) || "Yes".equalsIgnoreCase(withdrawStatus)) {
                                continue; // Skip this course if it is dropped or withdrawn
                            }

                            String courseCode = course.optString("CourseCode", "N/A");
                            String sectionName = course.optString("SectionName", "N/A");
                            String shortName = course.optString("ShortName", "N/A");
                            String roomName = course.optString("RoomName", "N/A");
                            String timeSlotName = course.optString("TimeSlotName", "N/A");

                            // Format room name
                            String formattedRoomName = formatRoomName(roomName);

                            // Extract the days and time
                            String[] timeDetails = extractDaysAndTime(timeSlotName);

                            // Check if the course is a lab by checking if the course code contains "Lab"

                            Log.d("Courses", courseCode+" "+sectionName+" "+shortName+" "+roomName+" "+timeSlotName);





                            // For each day in the timeDetails[0], find the corresponding cell





                            String[] days = timeDetails[0].split(", ");
                            for (String day : days) {
                                int rowIndex = -1;
                                int columnIndex = -1;

                                // Determine the row index based on the time slot (mapping to times)
                                String selectedSemesterIdString = selectedSemesterId; // Example of your selectedSemesterId
                                int selectedSemesterId = Integer.parseInt(selectedSemesterIdString); // Convert to int
                                if (selectedSemesterId >= 133 && selectedSemesterId <= 135) {
                                    if (timeDetails[1].contains("8:00")) rowIndex = 0;
                                    if (timeDetails[1].contains("9:25")) rowIndex = 1;
                                    if (timeDetails[1].contains("10:50")) rowIndex = 2;
                                    if (timeDetails[1].contains("12:15")) rowIndex = 3;
                                    if (timeDetails[1].contains("1:40")) rowIndex = 4;
                                    if (timeDetails[1].contains("3:05")) rowIndex = 5;
                                    if (timeDetails[1].contains("4:30")) rowIndex = 6;
                                }else{
                                    if (timeDetails[1].contains("8:00")) rowIndex = 0;
                                    if (timeDetails[1].contains("8:30")) rowIndex = 0;
                                    if (timeDetails[1].contains("10:10")) rowIndex = 1;
                                    if (timeDetails[1].contains("11:50")) rowIndex = 2;
                                    if (timeDetails[1].contains("1:30")) rowIndex = 3;
                                    if (timeDetails[1].contains("3:10")) rowIndex = 4;
                                    if (timeDetails[1].contains("4:50")) rowIndex = 5;
                                    if (timeDetails[1].contains("6:30")) rowIndex = 6;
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
                                    courseDetails[rowIndex][columnIndex] = courseCode + "(" + sectionName + ")" + "\n" + shortName + "\n" + formattedRoomName;
                                }
                            }
                        }

                        // Notify user that courses were successfully fetched
                        runOnUiThread(() -> {
                            if (courseDetailsIsEmpty()) {
                                Toast.makeText(my_routine.this, "No courses found.", Toast.LENGTH_SHORT).show();

                            } else {
                                Toast.makeText(my_routine.this, "Courses found.", Toast.LENGTH_SHORT).show();
                                cardView2.setVisibility(View.VISIBLE);
                            }
                        });

                    } catch (Exception e) {
                        e.printStackTrace();
                        runOnUiThread(() -> Toast.makeText(my_routine.this, "Error parsing schedule.", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    runOnUiThread(() -> Toast.makeText(my_routine.this, "Failed to fetch schedule.", Toast.LENGTH_SHORT).show());
                }
            }
        });
    }

    private boolean courseDetailsIsEmpty() {
        // Iterate through the courseDetails array to check if all elements are empty
        for (int i = 0; i < courseDetails.length; i++) {
            for (int j = 0; j < courseDetails[i].length; j++) {
                if (!courseDetails[i][j].isEmpty()) {
                    return false; // Return false if any element has course details
                }
            }
        }
        return true; // Return true if all elements are empty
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
        String selectedSemesterIdString = selectedSemesterId; // Example of your selectedSemesterId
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
        String selectedSemesterIdString = selectedSemesterId; // Example of your selectedSemesterId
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



    private String extractCourseCode(String cellText) {
        // Extract course code from a string like "CS101(Section1)" or "Lab"
        if (cellText != null && !cellText.isEmpty()) {
            String[] parts = cellText.split("\n");
            return parts[0]; // Return course code part
        }
        return "";
    }
    private String formatRoomName(String roomName) {
        if (roomName.startsWith("FUB-") || roomName.startsWith("AB3-")|| roomName.startsWith("AB1-")) {
            return roomName.split(" ")[0]; // Extract the building and room number part (e.g., FUB-501)
        } else {
            return "R-"+roomName.split(" ")[0].substring(0, 3); // Only take the first 3 characters for other room names
        }
    }

    private TextView createTextView(String text) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setPadding(10, 10, 10, 10);  // Optional: Add padding if needed

        // Set text color to white
        textView.setTextColor(Color.WHITE);

        // Set text size and make it bold
        textView.setTextSize(16);  // You can increase this value to make the font bigger
        textView.setTypeface(null, Typeface.BOLD);

        textView.setGravity(Gravity.CENTER);  // Center the text horizontally and vertically
        textView.setLayoutParams(new TableRow.LayoutParams(
                TableRow.LayoutParams.MATCH_PARENT,
                TableRow.LayoutParams.WRAP_CONTENT));
        return textView;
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
        // Define the message text
        String fullText = "Tired of the dull, plain routine your portal provides? Don’t want to spend time manually enhancing your course schedule? We’ve got you covered!\n\n" +
                "With the Beautify Routine feature, you can transform your existing routine into a visually appealing, color-coded schedule where each course is uniquely highlighted.\n\n" +
                "Why Use This Feature?\n" +
                "Save Time: No need to manually format your routine.\n" +
                "Unique Design: Each course gets its own unique color for easy differentiation.\n" +
                "Clear Visualization: Makes your schedule more engaging and easier to follow.\n\n" +
                "Important Note\n" +
                "This feature is designed to beautify the routine that you already took in a particular semester.\n" +
                "To create a completely new and custom routine, check out the Custom Routine section.\n\n";

        // Create a SpannableString to format the message
        SpannableString spannableString = new SpannableString(fullText);

        // Set the entire text color to black
        spannableString.setSpan(new ForegroundColorSpan(Color.BLACK), 0, fullText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        // Highlight the "Important Note" section in red
        String importantNote = "Important Note";
        int start = fullText.indexOf(importantNote);
        int end = start + importantNote.length();
        spannableString.setSpan(new ForegroundColorSpan(Color.RED), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        // Create the dialog title
        TextView titleView = new TextView(this);
        titleView.setText("\nBeautify Your Routine");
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
        dialog.getWindow().setBackgroundDrawableResource(R.drawable.dialog_rounded_border); // Apply rounded corner to the dialog window
        dialog.show();
    }


}
