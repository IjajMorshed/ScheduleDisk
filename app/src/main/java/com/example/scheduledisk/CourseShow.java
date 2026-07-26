package com.example.scheduledisk;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class CourseShow extends AppCompatActivity implements View.OnClickListener {

    private Button courseadd;
    private ListView listView;

    private CourseDB courseDB;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_course_show);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Course List");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        courseadd = (Button) findViewById(R.id.courseshowbtnid);
        listView = findViewById(R.id.courseListView);

        courseadd.setOnClickListener(this);
        courseDB = new CourseDB(this);

        loadTeachers();
    }
    protected void onResume() {
        super.onResume();
        loadTeachers();
    }
    private ArrayList<Integer> idList;
    private ArrayList<String> courseList;
    private void loadTeachers() {

        Cursor cursor = courseDB.showData();

        idList = new ArrayList<>();
        courseList = new ArrayList<>();

        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No Course Found", Toast.LENGTH_SHORT).show();
            listView.setAdapter(null);
            return;
        }

        while (cursor.moveToNext()) {

            int id = cursor.getInt(0);
            String name = cursor.getString(1);

            idList.add(id);
            courseList.add(name);
        }

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        courseList
                );

        listView.setAdapter(adapter);

        // click for edit
        listView.setOnItemClickListener((parent, view, position, id) -> {

            cursor.moveToPosition(position);

            int courseId = cursor.getInt(0);
            String course_name = cursor.getString(1);
            String course_code = cursor.getString(2);
            String credit= cursor.getString(3);

            Intent intent = new Intent(CourseShow.this, CourseEdit.class);

            intent.putExtra("id", courseId);
            intent.putExtra("course_name", course_name);
            intent.putExtra("course_code", course_code);
            intent.putExtra("credit", credit);

            startActivity(intent);
        });
    }

    @Override
    public void onClick(View v) {
        if(v.getId() == R.id.courseshowbtnid){
            Intent intent = new Intent(CourseShow.this, CourseAdd.class);
            startActivity(intent);
        }
    }
}