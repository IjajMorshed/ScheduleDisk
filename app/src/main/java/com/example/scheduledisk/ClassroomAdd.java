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

public class ClassroomAdd extends AppCompatActivity implements View.OnClickListener {

    ClassroomDB myDatabaseHelper;
    EditText classroomnameet;
    Button classroomaddbtn;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_classroom_add);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Classroom Add");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        myDatabaseHelper=new ClassroomDB(this);
        myDatabaseHelper.getWritableDatabase();

        classroomnameet=(EditText) findViewById(R.id.classroomnameid);

        classroomaddbtn=(Button) findViewById(R.id.classroomaddbtnid);

        classroomaddbtn.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        String classroom_name=classroomnameet.getText().toString();

        if(v.getId()==R.id.classroomaddbtnid){
            long rowid=myDatabaseHelper.insertData(classroom_name);

            if (rowid==-1){
                Toast.makeText(getApplicationContext(),"Error!!!..Try Again",Toast.LENGTH_SHORT).show();
            }else {
                Toast.makeText(getApplicationContext(),"Classroom Information is Added",Toast.LENGTH_SHORT).show();
            }
            classroomnameet.setText("");

        }
    }
}