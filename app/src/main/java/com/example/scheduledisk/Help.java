package com.example.scheduledisk;


import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class Help extends AppCompatActivity {

    private TextView tvHelp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("ScheduleDisk Help");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }


        tvHelp = findViewById(R.id.tvHelp);

        SpannableStringBuilder help = new SpannableStringBuilder();

        // Title
        addTitle(help, "ScheduleDisk Help\n\n");

        // Before Creating Routine
        addHeading(help, "Before Creating Routine\n");
        help.append("Before creating a class routine, you must add:\n\n");
        help.append("• Teachers\n");
        help.append("• Courses\n");
        help.append("• Batches\n");
        help.append("• Classrooms\n\n");

        // Create Routine
        addHeading(help, "Create Routine\n");
        help.append("1. Open the Create Routine page.\n");
        help.append("2. Select a Batch from the spinner.\n");
        help.append("3. Select the Day.\n");
        help.append("4. Select the Time Slot.\n");
        help.append("5. Choose the Course.\n");
        help.append("6. Choose the Teacher.\n");
        help.append("7. Choose the Classroom.\n");
        help.append("8. Save the routine.\n\n");

        // Working Days
        addHeading(help, "Working Days\n");
        help.append("Sunday\n");
        help.append("Monday\n");
        help.append("Tuesday\n");
        help.append("Wednesday\n");
        help.append("Thursday\n\n");

        // Time Slots
        addHeading(help, "Class Time\n");
        help.append("8:00 AM to 3:30 PM\n");
        help.append("Each class slot is 30 minutes.\n\n");

        // Conflict
        addHeading(help, "Conflict Checking\n");
        help.append("• The same teacher cannot be assigned to two batches at the same time.\n");
        help.append("• The same classroom cannot be assigned to two batches at the same time.\n");
        help.append("• If a conflict occurs, ScheduleDisk will display an error message.\n\n");

        // Credit
        addHeading(help, "Course Credit\n");
        help.append("Course hours are automatically checked.\n\n");
        help.append("3 Credit  = 3 Hours per week\n");
        help.append("1.5 Credit = 1.5 Hours per week\n");
        help.append("1 Credit  = 1 Hour per week\n\n");
        help.append("If the allocated hours exceed the course credit, an error message will appear.\n\n");

        // PDF
        addHeading(help, "Export PDF\n");
        help.append("• Export the routine for a single batch.\n");
        help.append("• Export a combined routine by selecting multiple batches.\n\n");

        // Feedback
        addHeading(help, "Feedback\n");
        help.append("Use the Feedback option to send suggestions or report problems.\n\n");


        tvHelp.setText(help);
    }

    // Large Title
    private void addTitle(SpannableStringBuilder sb, String text) {
        int start = sb.length();
        sb.append(text);
        sb.setSpan(new RelativeSizeSpan(1.7f), start, sb.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.setSpan(new StyleSpan(Typeface.BOLD), start, sb.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    // Medium Heading
    private void addHeading(SpannableStringBuilder sb, String text) {
        int start = sb.length();
        sb.append(text);
        sb.setSpan(new RelativeSizeSpan(1.3f), start, sb.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.setSpan(new StyleSpan(Typeface.BOLD), start, sb.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }
}