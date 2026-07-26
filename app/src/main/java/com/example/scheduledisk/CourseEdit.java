package com.example.scheduledisk;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CourseEdit extends AppCompatActivity {

    EditText corsenameEt, corsecodeEt, creditEt;
    Button updateBtn, deleteBtn;

    CourseDB db;
    int id;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_edit);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Course Edit");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        db = new CourseDB(this);

        // VIEW
        corsenameEt = (EditText) findViewById(R.id.coursenameid);
        corsecodeEt = (EditText) findViewById(R.id.coursecodeid);
        creditEt = (EditText) findViewById(R.id.creditid);

        updateBtn = (Button) findViewById(R.id.updateBtn);
        deleteBtn = (Button) findViewById(R.id.deleteBtn);

        // get data from intent
        Intent intent = getIntent();
        id = intent.getIntExtra("id", -1);

        corsenameEt.setText(intent.getStringExtra("course_name"));
        corsecodeEt.setText(intent.getStringExtra("course_code"));
        creditEt.setText(intent.getStringExtra("credit"));

        // UPDATE
        updateBtn.setOnClickListener(v -> {

            int result = db.updateCourse(
                    id,
                    corsenameEt.getText().toString(),
                    corsecodeEt.getText().toString(),
                    creditEt.getText().toString()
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

            int result = db.deleteCourse(id);

            if (result > 0) {
                Toast.makeText(this, "Deleted Successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Delete Failed", Toast.LENGTH_SHORT).show();
            }
        });
    }
}