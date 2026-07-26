package com.example.scheduledisk;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private Button teacherbtn,coursebtn,batchbtn,classroombtn,createroutinebtn;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        teacherbtn=(Button) findViewById(R.id.teacherbtnid);
        coursebtn=(Button) findViewById(R.id.coursebtnid);
        batchbtn=(Button) findViewById(R.id.batchbtnid);
        classroombtn=(Button) findViewById(R.id.classroombtnid);
        createroutinebtn=(Button) findViewById(R.id.createroutinebtnid);


        teacherbtn.setOnClickListener(this);
        coursebtn.setOnClickListener(this);
        batchbtn.setOnClickListener(this);
        classroombtn.setOnClickListener(this);
        createroutinebtn.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        if(v.getId()==R.id.teacherbtnid){
            Intent intent=new Intent(MainActivity.this,TeacherShow.class);
            startActivity(intent);
        }
        if (v.getId()==R.id.coursebtnid){
            Intent intent=new Intent(MainActivity.this,CourseShow.class);
            startActivity(intent);
        }
        if(v.getId()==R.id.batchbtnid){
            Intent intent=new Intent(MainActivity.this, BatchShow.class);
            startActivity(intent);
        }
        if(v.getId()==R.id.classroombtnid){
            Intent intent=new Intent(MainActivity.this, ClassroomShow.class);
            startActivity(intent);
        }
        if(v.getId()==R.id.createroutinebtnid){
            Intent intent=new Intent(MainActivity.this, CreateRoutine.class);
            startActivity(intent);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater menuInflater = getMenuInflater();
        menuInflater.inflate(R.menu.manu_items,menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if(item.getItemId()==R.id.feetbackid){
            Intent intent = new Intent(MainActivity.this, Feedback.class);
            startActivity(intent);
        }
        else if(item.getItemId()==R.id.helpid){
            Intent intent=new Intent(getApplicationContext(),Help.class);
            startActivity(intent);
        }

        return super.onOptionsItemSelected(item);
    }
}