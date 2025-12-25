package com.example.ewuease;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
public class login extends AppCompatActivity {
    private EditText usernameEditText, passwordEditText;
    private Button loginButton;
    private OkHttpClient client;
    private ImageView eyeIcon;
    private CheckBox rememberMeCheckbox;
    private SharedPreferences sharedPreferences;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        usernameEditText = findViewById(R.id.username);
        passwordEditText = findViewById(R.id.password);
        eyeIcon = findViewById(R.id.eye_icon);

        // For Student ID TextView
        TextView textView4 = findViewById(R.id.textView4);
        String text4 = "Student ID*";

// Create a SpannableString to style part of the text
        SpannableString spannableString4 = new SpannableString(text4);

// Change the color of the asterisk (*) to red
        spannableString4.setSpan(new ForegroundColorSpan(Color.RED), text4.indexOf('*'), text4.indexOf('*') + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

// Set the styled text to the TextView
        textView4.setText(spannableString4);

// For Password TextView
        TextView textView3 = findViewById(R.id.textView3);
        String text3 = "Password*";

// Create a SpannableString to style part of the text
        SpannableString spannableString3 = new SpannableString(text3);

// Change the color of the asterisk (*) to red
        spannableString3.setSpan(new ForegroundColorSpan(Color.RED), text3.indexOf('*'), text3.indexOf('*') + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

// Set the styled text to the TextView
        textView3.setText(spannableString3);




        rememberMeCheckbox = findViewById(R.id.rememberMeCheckbox);

        client = new OkHttpClient();
        sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);

        // Load saved credentials if "Remember Me" was checked
        loadSavedCredentials();
        // Add Student ID Masking
//        setupStudentIdMask();

        ImageView loginButton = findViewById(R.id.loginButton);

        loginButton.setOnClickListener(v -> performLogin());

        // Set up the before_you_login_button click listener
        ImageView beforeYouLoginButton = findViewById(R.id.before_you_login_button);
        beforeYouLoginButton.setOnClickListener(v -> showUsagePolicyPopup());

        eyeIcon.setOnClickListener(v -> togglePasswordVisibility());



    }

//    private void setupStudentIdMask() {
//        usernameEditText.addTextChangedListener(new TextWatcher() {
//            private boolean isUpdating = false;
//
//            @Override
//            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
//
//            @Override
//            public void onTextChanged(CharSequence s, int start, int before, int count) { }
//
//            @Override
//            public void afterTextChanged(Editable s) {
//                if (isUpdating) return;
//                isUpdating = true;
//
//                String raw = s.toString().replaceAll("[^0-9]", "");
//                StringBuilder formatted = new StringBuilder();
//
//                for (int i = 0, len = raw.length(); i < len; i++) {
//                    if (i == 4 || i == 5 || i == 7) formatted.append('-');
//                    formatted.append(raw.charAt(i));
//                }
//
//                usernameEditText.setText(formatted.toString());
//                usernameEditText.setSelection(formatted.length());
//                isUpdating = false;
//            }
//        });
//    }

    private void performLogin() {
        String url = "https://portal.ewubd.edu";
        if (rememberMeCheckbox.isChecked()) {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("Username", usernameEditText.getText().toString());
            editor.putString("Password", passwordEditText.getText().toString());
            editor.putBoolean("RememberMe", true);
            editor.apply();
        } else {
            clearSavedCredentials();
        }
        // Step 1: Retrieve ASP.NET_SessionId
        Request initialRequest = new Request.Builder().url(url).build();

        client.newCall(initialRequest).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(login.this, "Request failed", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String sessionId = null;

                    for (String header : response.headers("Set-Cookie")) {
                        if (header.startsWith("ASP.NET_SessionId")) {
                            sessionId = header.split(";")[0].split("=")[1];
                            break;
                        }
                    }

                    if (sessionId != null) {
                        performPostRequest(sessionId);
                    } else {
                        runOnUiThread(() -> Toast.makeText(login.this, "Session ID Not Found", Toast.LENGTH_SHORT).show());
                    }
                }
            }
        });
    }

    private void performPostRequest(String sessionId) {
        String loginUrl = "https://portal.ewubd.edu/";
        String username = usernameEditText.getText().toString();
        String password = passwordEditText.getText().toString();

        FormBody formBody = new FormBody.Builder()
                .add("Username", username)
                .add("Password", password)
                .add("Answer", "22")
                .add("FirstNo", "7")
                .add("SecondNo", "15")
                .build();

        Request loginRequest = new Request.Builder()
                .url(loginUrl)
                .header("Cookie", "ASP.NET_SessionId=" + sessionId)
                .header("Origin", "https://portal.ewubd.edu")
                .header("Referer", "https://portal.ewubd.edu/")
                .post(formBody)
                .build();

        client.newCall(loginRequest).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(login.this, "Login request failed", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    validateLogin(sessionId);
                } else {
                    runOnUiThread(() -> showPopup("Wrong Credential. Try Again"));
                }
            }
        });
    }

    private void validateLogin(String sessionId) {
        String validateUrl = "https://portal.ewubd.edu/api/StudentProfile/GetStudentProfile";

        Request validateRequest = new Request.Builder()
                .url(validateUrl)
                .header("Cookie", "ASP.NET_SessionId=" + sessionId)
                .header("Referer", "https://portal.ewubd.edu/Home/Profile")
                .build();

        client.newCall(validateRequest).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(login.this, "Validation failed", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && !response.body().string().contains("Unauthorized")) {
                    // Login successful, proceed to next page
                    Intent intent = new Intent(login.this, menu.class);
                    intent.putExtra("SessionID", sessionId);
                    startActivity(intent);
                } else {
                    runOnUiThread(() -> showPopup("Wrong Credential. Try Again"));
                }
            }
        });
    }

    private void showPopup(String message) {
        new AlertDialog.Builder(login.this)
                .setTitle("Login Failed")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
    private void loadSavedCredentials() {
        boolean rememberMe = sharedPreferences.getBoolean("RememberMe", false);
        if (rememberMe) {
            String savedUsername = sharedPreferences.getString("Username", "");
            String savedPassword = sharedPreferences.getString("Password", "");
            usernameEditText.setText(savedUsername);
            passwordEditText.setText(savedPassword);
            rememberMeCheckbox.setChecked(true);
        }
    }

    private void clearSavedCredentials() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove("Username");
        editor.remove("Password");
        editor.remove("RememberMe");
        editor.apply();
    }

    private void togglePasswordVisibility() {
        if (passwordEditText.getInputType() == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
            // Show password
            passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            eyeIcon.setImageResource(R.drawable.eye_icon); // Update to an open-eye icon
        } else {
            // Hide password
            passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            eyeIcon.setImageResource(R.drawable.eye_icon); // Update to a closed-eye icon
        }
        // Move cursor to the end
        passwordEditText.setSelection(passwordEditText.length());
    }
    // Method to show usage policy popup
    private void showUsagePolicyPopup() {
        // Define the text for the dialog
        String fullText = "\nThis application uses East West University’s Student Portal API to provide its features and services.\n\n" +
                "We strictly do not store any sensitive information, such as Student IDs, passwords, or any other personal details, either locally or on any external server. All data is directly processed through the official API without retention or logging.\n\n" +
                "Usage Policy:\n" +
                "Only current students of East West University (EWU) with active student IDs on the official university portal are authorized to use this application.\n\n" +
                "By logging in, you confirm that you trust this application and understand its purpose and limitations.\n\n" +
                "Developer Information:\n" +
                "This application is proudly developed by:\n" +
                "Rafid Rahman\n" +
                "Akhiba Akter\n" +
                "Dipti Banik\n" +
                "Auparajita Roy\n" +
                "Shawchol Chandra Ghosh\n\n" +
                "If you have any concerns or questions about privacy or functionality, feel free to contact the development team.";

        // Create a SpannableString to allow for text color formatting
        SpannableString spannableString = new SpannableString(fullText);
        spannableString.setSpan(new ForegroundColorSpan(Color.BLACK), 0, fullText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        // Define the part of the text that should be red
        String redText = "We strictly do not store any sensitive information, such as Student IDs, passwords, or any other personal details, either locally or on any external server. All data is directly processed through the official API without retention or logging.";

        // Apply the red color to that part of the string
        int start = fullText.indexOf(redText);
        int end = start + redText.length();
        spannableString.setSpan(new ForegroundColorSpan(Color.RED), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        // Create a custom layout for the dialog title
        TextView titleView = new TextView(this);
        titleView.setText("\nPrivacy Policy & Disclaimer");
        titleView.setTextColor(Color.BLACK);
        titleView.setTextSize(20f);
        titleView.setTypeface(null, Typeface.BOLD);
        titleView.setGravity(Gravity.CENTER); // Center the title

        // Create the dialog and apply customizations
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        builder.setCustomTitle(titleView)  // Use custom title
                .setMessage(spannableString)  // Set the formatted message
                .setPositiveButton("I Understand!", null);

        // Create the dialog
        AlertDialog dialog = builder.create();

        // Apply rounded corners and a border to the dialog's window
        dialog.getWindow().setBackgroundDrawableResource(R.drawable.dialog_rounded_border);

        dialog.show();
    }


}
