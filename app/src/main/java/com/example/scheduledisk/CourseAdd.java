package com.example.scheduledisk;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CourseAdd extends AppCompatActivity implements View.OnClickListener {

    CourseDB myDatabaseHelper;

    EditText courseNameet,courseCodeet,creditet;
    Button courseaddbtn;
    @Override
    protected void onCreate(Bundle savedInstanceState)  {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_course_add);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Course Add");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        myDatabaseHelper = new CourseDB(this);
        myDatabaseHelper.getWritableDatabase();

        courseNameet=(EditText) findViewById(R.id.coursenameid);
        courseCodeet=(EditText) findViewById(R.id.coursecodeid);
        creditet=(EditText) findViewById(R.id.coursecreditid);
        courseaddbtn=(Button) findViewById(R.id.courseaddbtnid);

        courseaddbtn.setOnClickListener(this);


    }

    @Override
    public void onClick(View v) {
        String course_name=courseNameet.getText().toString();
        String course_code=courseCodeet.getText().toString();
        String credit =creditet.getText().toString();

        if(v.getId()==R.id.courseaddbtnid){
            long rowid=myDatabaseHelper.insertData(course_name,course_code,credit);

            if (rowid==-1){
                Toast.makeText(getApplicationContext(),"Error!!!..Try Again",Toast.LENGTH_SHORT).show();
            }else {
                Toast.makeText(getApplicationContext(),"Course Information is Added",Toast.LENGTH_SHORT).show();
            }
            courseNameet.setText("");
            courseCodeet.setText("");
            creditet.setText("");
        }
    }
}