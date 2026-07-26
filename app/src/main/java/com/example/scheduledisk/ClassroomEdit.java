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

public class ClassroomEdit extends AppCompatActivity {

    EditText classroomnameet;
    Button updateBtn, deleteBtn;

    ClassroomDB db;

    int id;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_classroom_edit);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Classroom Edit");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        db = new ClassroomDB(this);


        classroomnameet = findViewById(R.id.classroomnameid);

        updateBtn = findViewById(R.id.updateBtn);
        deleteBtn = findViewById(R.id.deleteBtn);


        // Get data from ClassroomShow
        Intent intent = getIntent();

        id = intent.getIntExtra("id", -1);

        classroomnameet.setText(
                intent.getStringExtra("classroom")
        );



        // UPDATE

        updateBtn.setOnClickListener(v -> {


            String classroomName = classroomnameet.getText().toString();


            int result = db.updateClassroom(id, classroomName);


            if(result > 0){

                Toast.makeText(
                        this,
                        "Classroom Updated Successfully",
                        Toast.LENGTH_SHORT
                ).show();

                finish();

            }else{

                Toast.makeText(
                        this,
                        "Update Failed",
                        Toast.LENGTH_SHORT
                ).show();
            }

        });



        // DELETE

        deleteBtn.setOnClickListener(v -> {


            int result = db.deleteClassroom(id);


            if(result > 0){

                Toast.makeText(
                        this,
                        "Classroom Deleted Successfully",
                        Toast.LENGTH_SHORT
                ).show();

                finish();

            }else{

                Toast.makeText(
                        this,
                        "Delete Failed",
                        Toast.LENGTH_SHORT
                ).show();
            }

        });

    }
}