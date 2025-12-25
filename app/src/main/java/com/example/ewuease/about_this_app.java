package com.example.ewuease;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class about_this_app extends AppCompatActivity {

    private ImageView upArrow1, upArrow2, upArrow3;
    private TextView stepDesc1, stepDesc2, stepDesc3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_about_this_app);

        // Initialize views
        upArrow1 = findViewById(R.id.up_arrow1);
        upArrow2 = findViewById(R.id.up_arrow2);
        upArrow3 = findViewById(R.id.up_arrow3);

        stepDesc1 = findViewById(R.id.step_desc1);
        stepDesc2 = findViewById(R.id.step_desc2);
        stepDesc3 = findViewById(R.id.step_desc3);
        ImageView backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> {
            // Handle back button press
            onBackPressed();  // This will simulate pressing the physical back button
        });
        // Set descriptions
        stepDesc1.setText("Purpose of this app is to let enrolled students of EWU of any department to have an easy to access to schedules of their respective courses of a semester, along with features like beautifying routines and to make customized class schedule according to their convenience for upcoming semester.");

        SpannableString desc2Text = new SpannableString("We are students from Computer Science Department of East West University. We have developed this app as a part of our course project to make students' life easier and organized. \n" +
                "Team Members and Contact Info\n" +
                "Rafid Rahman (binfile020@gmail.com)\n" +
                "Akhiba Akhter (2022-2-60-066@std.ewubd.edu)\n" +
                "Dipti Banik (2022-2-60-075@std.ewubd.edu)\n" +
                "Shawchol Chandra Ghosh (2022-2-60-078@std.ewubd.edu)\n" +
                "Auparajita Roy (2022-2-60-076@std.ewubd.edu)");

        makeEmailClickable(desc2Text, "binfile020@gmail.com");
        makeEmailClickable(desc2Text, "2022-2-60-066@std.ewubd.edu");
        makeEmailClickable(desc2Text, "2022-2-60-075@std.ewubd.edu");
        makeEmailClickable(desc2Text, "2022-2-60-078@std.ewubd.edu");
        makeEmailClickable(desc2Text, "2022-2-60-076@std.ewubd.edu");
        stepDesc2.setText(desc2Text);
        stepDesc2.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());

        SpannableString desc3Text = new SpannableString("This application uses East West University’s Student Portal API to provide its features and services. \n" +
                "We strictly do not store any sensitive information, such as Student IDs, passwords, or any other personal details, either locally or on any external server. All data is directly processed through the official API without retention or logging.\n" +
                "Usage Policy:\n• Only current students of East West University (EWU) with active student IDs on the official university portal are authorized to use this application.\n" +
                "• By logging in, you confirm that you trust this application and understand its purpose and limitations.");

        int start = desc3Text.toString().indexOf("We strictly do not store");
        int end = desc3Text.toString().indexOf("logging.") + "logging.".length();
        desc3Text.setSpan(new ForegroundColorSpan(Color.RED), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        stepDesc3.setText(desc3Text);

        // Set OnClickListeners for the arrows
        upArrow1.setOnClickListener(view -> toggleVisibility(1));
        upArrow2.setOnClickListener(view -> toggleVisibility(2));
        upArrow3.setOnClickListener(view -> toggleVisibility(3));

        // Apply window insets for edge-to-edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void makeEmailClickable(SpannableString text, String email) {
        int start = text.toString().indexOf(email);
        if (start != -1) {
            text.setSpan(new ClickableSpan() {
                @Override
                public void onClick(View widget) {
                    Intent emailIntent = new Intent(Intent.ACTION_SEND);
                    emailIntent.setType("message/rfc822");
                    emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{email});
                    emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Contact from EWU App");
                    try {
                        startActivity(Intent.createChooser(emailIntent, "Send Email"));
                    } catch (android.content.ActivityNotFoundException ex) {
                        // Handle case where no email app is installed
                    }
                }
            }, start, start + email.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            text.setSpan(new ForegroundColorSpan(Color.BLUE), start, start + email.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    // Toggle visibility of the descriptions and change arrow images
    private void toggleVisibility(int arrowId) {
        switch (arrowId) {
            case 1:
                toggleArrow(upArrow1, stepDesc1, upArrow2, upArrow3, stepDesc2, stepDesc3);
                break;
            case 2:
                toggleArrow(upArrow2, stepDesc2, upArrow1, upArrow3, stepDesc1, stepDesc3);
                break;
            case 3:
                toggleArrow(upArrow3, stepDesc3, upArrow1, upArrow2, stepDesc1, stepDesc2);
                break;
        }
    }

    private void toggleArrow(ImageView activeArrow, TextView activeDesc, ImageView arrow1, ImageView arrow2, TextView desc1, TextView desc2) {
        if (activeArrow.getDrawable().getConstantState().equals(getResources().getDrawable(R.drawable.up_arrow_icon).getConstantState())) {
            activeArrow.setImageResource(R.drawable.down_arrow_icon);
            activeDesc.setVisibility(View.VISIBLE);
        } else {
            activeArrow.setImageResource(R.drawable.up_arrow_icon);
            activeDesc.setVisibility(View.GONE);
        }
        resetArrow(arrow1, desc1);
        resetArrow(arrow2, desc2);
    }

    private void resetArrow(ImageView arrow, TextView desc) {
        arrow.setImageResource(R.drawable.up_arrow_icon);
        desc.setVisibility(View.GONE);
    }
}
