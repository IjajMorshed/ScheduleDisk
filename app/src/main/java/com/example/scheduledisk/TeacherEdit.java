package com.example.scheduledisk;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class TeacherEdit extends AppCompatActivity {

    EditText nameEt, shortEt, phoneEt;
    Button updateBtn, deleteBtn;

    TeacherDB db;
    int id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_edit);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Teacher Edit");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // MODEL
        db = new TeacherDB(this);

        // VIEW
        nameEt = findViewById(R.id.nameEt);
        shortEt = findViewById(R.id.shortEt);
        phoneEt = findViewById(R.id.phoneEt);

        updateBtn = findViewById(R.id.updateBtn);
        deleteBtn = findViewById(R.id.deleteBtn);

        // get data from intent
        Intent intent = getIntent();
        id = intent.getIntExtra("id", -1);

        nameEt.setText(intent.getStringExtra("name"));
        shortEt.setText(intent.getStringExtra("short"));
        phoneEt.setText(intent.getStringExtra("phone"));

        // UPDATE
        updateBtn.setOnClickListener(v -> {

            int result = db.updateTeacher(
                    id,
                    nameEt.getText().toString(),
                    shortEt.getText().toString(),
                    phoneEt.getText().toString()
            );

            if (result > 0) {
                Toast.makeText(this, "Updated Successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Update Failed", Toast.LENGTH_SHORT).show();
            }
        });

        // DELETE
        deleteBtn.setOnClickListener(v -> {

            int result = db.deleteTeacher(id);

            if (result > 0) {
                Toast.makeText(this, "Deleted Successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Delete Failed", Toast.LENGTH_SHORT).show();
            }
        });
    }
}