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

public class BatchAdd extends AppCompatActivity implements View.OnClickListener {

    private EditText batchNoet, sessionet;
    private Button batchaddbtn;

    BatchDB myDatabaseHelper;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_batch_add);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Batch Add");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        myDatabaseHelper = new BatchDB(this);
        myDatabaseHelper.getWritableDatabase();


        batchNoet = findViewById(R.id.batchnoid);
        sessionet = findViewById(R.id.sessionid);

        batchaddbtn = findViewById(R.id.batchaddbtnid);


        batchaddbtn.setOnClickListener(this);
    }


    @Override
    public void onClick(View v) {


        String batch_no = batchNoet.getText().toString();
        String session = sessionet.getText().toString();


        if(v.getId() == R.id.batchaddbtnid){


            long rowid = myDatabaseHelper.insertData(batch_no, session);


            if(rowid == -1){

                Toast.makeText(
                        getApplicationContext(),
                        "Already existed",
                        Toast.LENGTH_SHORT
                ).show();

            }else{

                Toast.makeText(
                        getApplicationContext(),
                        "Batch Information is Added",
                        Toast.LENGTH_SHORT
                ).show();
            }


            batchNoet.setText("");
            sessionet.setText("");


            Intent intent = new Intent(BatchAdd.this, BatchShow.class);
            startActivity(intent);

        }
    }
}