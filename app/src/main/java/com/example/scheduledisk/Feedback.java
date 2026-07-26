package com.example.scheduledisk;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Feedback extends AppCompatActivity {

    EditText etName, etMessage;
    Button btnClear, btnSend;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        // Action Bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("ScheduleDisk Feedback");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Connect XML views
        etName = findViewById(R.id.etName);
        etMessage = findViewById(R.id.etMessage);

        btnClear = findViewById(R.id.btnClear);
        btnSend = findViewById(R.id.btnSend);


        // Clear Button
        btnClear.setOnClickListener(v -> {
            etName.setText("");
            etMessage.setText("");
        });


        // Send Feedback Button
        btnSend.setOnClickListener(v -> {

            String name = etName.getText().toString().trim();
            String message = etMessage.getText().toString().trim();


            // Validation
            if (name.isEmpty()) {
                etName.setError("Enter your name");
                etName.requestFocus();
                return;
            }

            if (message.isEmpty()) {
                etMessage.setError("Enter your message");
                etMessage.requestFocus();
                return;
            }


            // Email Intent
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:"));

            intent.putExtra(Intent.EXTRA_EMAIL,
                    new String[]{"ijajmorshed732@gmail.com"});

            intent.putExtra(Intent.EXTRA_SUBJECT,
                    "Feedback from ScheduleDisk App");

            intent.putExtra(Intent.EXTRA_TEXT,
                    "Name: " + name +
                            "\n\nMessage: " + message);


            try {
                startActivity(Intent.createChooser(intent, "Send Feedback Using"));

                Toast.makeText(
                        Feedback.this,
                        "Opening email app...",
                        Toast.LENGTH_SHORT
                ).show();

            } catch (Exception e) {

                Toast.makeText(
                        Feedback.this,
                        "No email application found",
                        Toast.LENGTH_SHORT
                ).show();
            }


            // Clear fields after sending
            etName.setText("");
            etMessage.setText("");

        });

    }


    // Back button in ActionBar
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}