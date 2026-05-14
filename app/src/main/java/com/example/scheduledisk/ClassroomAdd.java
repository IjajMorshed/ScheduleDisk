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
    EditText classroomnameet,classstarttimeet,classendtimeet;
    Button classroomaddbtn;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_classroom_add);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        myDatabaseHelper=new ClassroomDB(this);
        myDatabaseHelper.getWritableDatabase();

        classroomnameet=(EditText) findViewById(R.id.classroomnameid);
        classstarttimeet=(EditText) findViewById(R.id.classstarttimeid);
        classendtimeet=(EditText) findViewById(R.id.classendtimeid);

        classroomaddbtn=(Button) findViewById(R.id.classroomaddbtnid);

        classroomaddbtn.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        String classroom_name=classroomnameet.getText().toString();
        String class_start_time=classstarttimeet.getText().toString();
        String class_end_time=classendtimeet.getText().toString();

        if(v.getId()==R.id.classroomaddbtnid){
            long rowid=myDatabaseHelper.insertData(classroom_name,class_start_time,class_end_time);

            if (rowid==-1){
                Toast.makeText(getApplicationContext(),"Error!!!..Try Again",Toast.LENGTH_SHORT).show();
            }else {
                Toast.makeText(getApplicationContext(),"Classroom Information is Added",Toast.LENGTH_SHORT).show();
            }
            classroomnameet.setText("");
            classstarttimeet.setText("");
            classendtimeet.setText("");
        }
    }
}