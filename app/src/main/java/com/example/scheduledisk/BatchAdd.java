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

public class BatchAdd extends AppCompatActivity implements View.OnClickListener {

    BatchDB myDatabaseHelper;

    EditText batchNoet,sessionet;
    Button batchaddbtn;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_batch_add);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        myDatabaseHelper = new BatchDB(this);
        myDatabaseHelper.getWritableDatabase();

        batchNoet=(EditText) findViewById(R.id.batchnoid);
        sessionet=(EditText) findViewById(R.id.sessionid);

        batchaddbtn=(Button) findViewById(R.id.batchaddbtnid);

        batchaddbtn.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        String batch_no=batchNoet.getText().toString();
        String session=sessionet.getText().toString();

        if(v.getId()==R.id.batchaddbtnid){
            long rowid=myDatabaseHelper.insertData(batch_no,session);

            if (rowid==-1){
                Toast.makeText(getApplicationContext(),"Error!!!..Try Again",Toast.LENGTH_SHORT).show();
            }else {
                Toast.makeText(getApplicationContext(),"Batch Information is Added",Toast.LENGTH_SHORT).show();
            }
            batchNoet.setText("");
            sessionet.setText("");
        }
    }
}