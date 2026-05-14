package com.example.scheduledisk;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.widget.Toast;

import androidx.annotation.Nullable;

public class ClassroomDB extends SQLiteOpenHelper {

    private static final String DATABASE_NAME="ScheduleDisk";
    private static final String TABLE_NAME="ClassroomTable";
    private static final int VERSION_NO=16;
    private static final String ID="id";
    private static final String CLASSROOM_NAME="ClassroomName";
    private static final String CLASS_START_TIME="StartTime";
    private static final String CLASS_END_TIME="EndTime";
    private static final String CREATE_TABLE="CREATE TABLE "+TABLE_NAME+"("+ID+" INTEGER PRIMARY KEY AUTOINCREMENT,"+CLASSROOM_NAME+" VARCHAR(50) NOT NULL ,"+CLASS_START_TIME+" varchar(30)  NOT NULL,"+CLASS_END_TIME+" varchar(30)  NOT NULL )";
    private static final String DROP_TABLE="DROP TABLE IF EXISTS "+TABLE_NAME;
    private Context context;

    public ClassroomDB(@Nullable Context context) {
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
    public long insertData(String classroom_name,String class_start_time,String class_end_time) {
        SQLiteDatabase db= this.getWritableDatabase();
        ContentValues contentValues=new ContentValues();

        contentValues.put(CLASSROOM_NAME,classroom_name);
        contentValues.put(CLASS_START_TIME,class_start_time);
        contentValues.put(CLASS_END_TIME,class_end_time);

        long rowid=db.insert(TABLE_NAME,null,contentValues);
        return rowid;

    }
}
