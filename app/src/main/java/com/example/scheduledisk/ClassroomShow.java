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

public class ClassroomShow extends AppCompatActivity implements View.OnClickListener {


    private Button classroomAdd;
    private ListView listView;

    private ClassroomDB classroomDB;


    private ArrayList<Integer> idList;
    private ArrayList<String> classroomList;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_classroom_show);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Classroom List");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {

            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            v.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom
            );

            return insets;
        });



        classroomAdd = findViewById(R.id.classroomshowbtnid);

        listView = findViewById(R.id.classroomListView);



        classroomAdd.setOnClickListener(this);


        classroomDB = new ClassroomDB(this);


        loadClassrooms();

    }



    @Override
    protected void onResume() {

        super.onResume();

        loadClassrooms();

    }



    private void loadClassrooms() {


        Cursor cursor = classroomDB.showData();


        idList = new ArrayList<>();

        classroomList = new ArrayList<>();



        if(cursor.getCount() == 0){

            Toast.makeText(
                    this,
                    "No Classroom Found",
                    Toast.LENGTH_SHORT
            ).show();


            listView.setAdapter(null);

            return;
        }



        while(cursor.moveToNext()){


            int id = cursor.getInt(0);

            String classroomName = cursor.getString(1);



            idList.add(id);

            classroomList.add(classroomName);

        }




        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                classroomList
        );



        listView.setAdapter(adapter);




        listView.setOnItemClickListener((parent, view, position, itemId) -> {



            cursor.moveToPosition(position);



            int classroomId = cursor.getInt(0);

            String classroomName = cursor.getString(1);




            Intent intent = new Intent(
                    ClassroomShow.this,
                    ClassroomEdit.class
            );



            intent.putExtra("id", classroomId);

            intent.putExtra("classroom", classroomName);



            startActivity(intent);


        });


    }




    @Override
    public void onClick(View v) {


        if(v.getId() == R.id.classroomshowbtnid){


            Intent intent = new Intent(
                    ClassroomShow.this,
                    ClassroomAdd.class
            );


            startActivity(intent);

        }

    }

}