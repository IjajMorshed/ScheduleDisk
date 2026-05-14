package com.example.scheduledisk;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.widget.Toast;

import androidx.annotation.Nullable;

public class BatchDB extends SQLiteOpenHelper {
    private static final String DATABASE_NAME="ScheduleDisk";
    private static final String TABLE_NAME="BatchTable";
    private static final int VERSION_NO=16;
    private static final String ID="id";
    private static final String BATCH_NO="BatchNo";
    private static final String SESSION="Session";
    private static final String CREATE_TABLE="CREATE TABLE "+TABLE_NAME+"("+ID+" INTEGER PRIMARY KEY AUTOINCREMENT,"+BATCH_NO+" VARCHAR(50) UNIQUE NOT NULL ,"+SESSION+" varchar(10)  NOT NULL )";
    private static final String DROP_TABLE="DROP TABLE IF EXISTS "+TABLE_NAME;
    private Context context;


    public BatchDB(@Nullable Context context) {
        super(context, DATABASE_NAME, null, VERSION_NO);
        this.context=context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try{
            Toast.makeText(context,"OnCreate is called",Toast.LENGTH_SHORT).show();
            db.execSQL(CREATE_TABLE);
        }catch(Exception e){
            Toast.makeText(context,"Exception"+e,Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        try {
            Toast.makeText(context,"OnUpdate is called ",Toast.LENGTH_SHORT).show();
            db.execSQL(DROP_TABLE);
            onCreate(db);
        }catch (Exception e){
            Toast.makeText(context,"Exception "+e,Toast.LENGTH_SHORT).show();
        }
    }

    public long insertData(String batch_no, String session) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(BATCH_NO, batch_no);
        contentValues.put(SESSION, session);
        long rowid = db.insert(TABLE_NAME, null, contentValues);
        return rowid;
    }
}
