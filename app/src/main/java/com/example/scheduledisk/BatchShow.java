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

public class BatchShow extends AppCompatActivity implements View.OnClickListener {

    private Button batchAdd;
    private ListView listView;

    private BatchDB batchDB;

    private ArrayList<Integer> idList;
    private ArrayList<String> batchList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_batch_show);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Batch List");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        batchAdd = findViewById(R.id.batchshowbtnid);
        listView = findViewById(R.id.batchListView);

        batchAdd.setOnClickListener(this);

        batchDB = new BatchDB(this);

        loadBatches();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBatches();
    }

    private void loadBatches() {

        Cursor cursor = batchDB.showData();

        idList = new ArrayList<>();
        batchList = new ArrayList<>();

        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No Batch Found", Toast.LENGTH_SHORT).show();
            listView.setAdapter(null);
            return;
        }

        while (cursor.moveToNext()) {

            int id = cursor.getInt(0);
            String batchName = cursor.getString(1);

            idList.add(id);
            batchList.add(batchName);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                batchList
        );

        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {

            cursor.moveToPosition(position);

            int batchId = cursor.getInt(0);
            String batchName = cursor.getString(1);
            String session = cursor.getString(2);

            Intent intent = new Intent(BatchShow.this, BatchEdit.class);

            intent.putExtra("id", batchId);
            intent.putExtra("batch", batchName);
            intent.putExtra("session", session);

            startActivity(intent);
        });
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.batchshowbtnid) {
            Intent intent = new Intent(BatchShow.this, BatchAdd.class);
            startActivity(intent);
        }
    }
}