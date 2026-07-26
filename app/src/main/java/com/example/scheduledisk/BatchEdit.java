package com.example.scheduledisk;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class BatchEdit extends AppCompatActivity {

    EditText batchNameEt, sessionEt;
    Button updateBtn, deleteBtn;

    BatchDB db;
    int id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_batch_edit);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Batch Edit");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Database
        db = new BatchDB(this);

        // Views
        batchNameEt = findViewById(R.id.batchnoid);
        sessionEt = findViewById(R.id.sessionid);

        updateBtn = findViewById(R.id.updateBtn);
        deleteBtn = findViewById(R.id.deleteBtn);

        // Get data from Intent
        Intent intent = getIntent();

        id = intent.getIntExtra("id", -1);
        batchNameEt.setText(intent.getStringExtra("batch"));
        sessionEt.setText(intent.getStringExtra("session"));

        // Update
        updateBtn.setOnClickListener(v -> {

            int result = db.updateBatch(
                    id,
                    batchNameEt.getText().toString(),
                    sessionEt.getText().toString()
            );

            if (result > 0) {
                Toast.makeText(this, "Batch Updated Successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Update Failed", Toast.LENGTH_SHORT).show();
            }
        });

        // Delete
        deleteBtn.setOnClickListener(v -> {

            int result = db.deleteBatch(id);

            if (result > 0) {
                Toast.makeText(this, "Batch Deleted Successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Delete Failed", Toast.LENGTH_SHORT).show();
            }
        });
    }
}