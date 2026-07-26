package com.example.scheduledisk;

import android.content.Intent;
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

public class TeacherAdd extends AppCompatActivity implements View.OnClickListener {

    private EditText nameet,shortnameet,phoneet;
    private Button teacheradd;
    TeacherDB myDatabaseHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_teacher_add);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Teacher Add");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        myDatabaseHelper = new TeacherDB(this);
        myDatabaseHelper.getWritableDatabase();

        nameet= (EditText) findViewById(R.id.teachernameid);
        shortnameet=(EditText) findViewById(R.id.teachershortnameid);
        phoneet=(EditText) findViewById(R.id.teacherphoneid);

        teacheradd=(Button) findViewById(R.id.teacheraddbtnid);

        teacheradd.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        String name=nameet.getText().toString();
        String short_name=shortnameet.getText().toString();
        String phone =phoneet.getText().toString();

        if(v.getId()==R.id.teacheraddbtnid){
            long rowid=myDatabaseHelper.insertData(name,short_name,phone);

            if (rowid==-1){
                Toast.makeText(getApplicationContext(),"Error!!!..Try Again",Toast.LENGTH_SHORT).show();
            }else {
                Toast.makeText(getApplicationContext(),"Teacher Information is Added",Toast.LENGTH_SHORT).show();
            }
            nameet.setText("");
            shortnameet.setText("");
            phoneet.setText("");

        }
    }
}