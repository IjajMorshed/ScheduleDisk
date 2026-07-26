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

public class TeacherShow extends AppCompatActivity implements View.OnClickListener {

    private Button teacheradd;
    private ListView listView;

    private TeacherDB teacherDB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_teacher_show);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Teacher List");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        teacheradd = findViewById(R.id.teachershowbtnid);
        listView = findViewById(R.id.teacherListView);

        teacheradd.setOnClickListener(this);
        teacherDB = new TeacherDB(this);

        loadTeachers();
    }
    protected void onResume() {
        super.onResume();
        loadTeachers();
    }

    private ArrayList<Integer> idList;
    private ArrayList<String> teacherList;

    private void loadTeachers() {

        Cursor cursor = teacherDB.showData();

        idList = new ArrayList<>();
        teacherList = new ArrayList<>();

        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No Teacher Found", Toast.LENGTH_SHORT).show();
            listView.setAdapter(null);
            return;
        }

        while (cursor.moveToNext()) {

            int id = cursor.getInt(0);
            String name = cursor.getString(1);

            idList.add(id);
            teacherList.add(name);
        }

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        teacherList
                );

        listView.setAdapter(adapter);

        // click for edit
        listView.setOnItemClickListener((parent, view, position, id) -> {

            cursor.moveToPosition(position);

            int teacherId = cursor.getInt(0);
            String name = cursor.getString(1);
            String shortName = cursor.getString(2);
            String phone = cursor.getString(3);

            Intent intent = new Intent(TeacherShow.this, TeacherEdit.class);

            intent.putExtra("id", teacherId);
            intent.putExtra("name", name);
            intent.putExtra("short", shortName);
            intent.putExtra("phone", phone);

            startActivity(intent);
        });

    }

    @Override
    public void onClick(View v) {
        if(v.getId() == R.id.teachershowbtnid){
            Intent intent = new Intent(TeacherShow.this, TeacherAdd.class);
            startActivity(intent);
        }
    }


}