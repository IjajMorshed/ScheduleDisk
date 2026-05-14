package com.example.scheduledisk;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.widget.Toast;

import android.database.Cursor;

import androidx.annotation.Nullable;

public class TeacherDB extends SQLiteOpenHelper {
    private static final String DATABASE_NAME="ScheduleDisk";
    private static final String TABLE_NAME="TeacherTable";
    private static final int VERSION_NO=16;
    private static final String ID="id";
    private static final String NAME="Name";
    private static final String SHORT_NAME="Short_Name";
    private static final String PHONE="Phone";
    private static final String CREATE_TABLE="CREATE TABLE "+TABLE_NAME+"("+ID+" INTEGER PRIMARY KEY AUTOINCREMENT,"+NAME+" VARCHAR(50) NOT NULL ,"+SHORT_NAME+" varchar(10) UNIQUE NOT NULL,"+PHONE+" VARCHAR(15) NOT NULL )";
    private static final String DROP_TABLE="DROP TABLE IF EXISTS "+TABLE_NAME;
    private Context context;
    public TeacherDB(@Nullable Context context) {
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

    public long insertData(String name,String short_name,String phone) {
        SQLiteDatabase db= this.getWritableDatabase();
        ContentValues contentValues=new ContentValues();
        contentValues.put(NAME,name);
        contentValues.put(SHORT_NAME,short_name);
        contentValues.put(PHONE,phone);
        long rowid=db.insert(TABLE_NAME,null,contentValues);
        return rowid;

    }
    public int updateTeacher(int id, String name, String shortName, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("Name", name);
        values.put("Short_Name", shortName);
        values.put("Phone", phone);
        return db.update("TeacherTable", values, "id=?", new String[]{String.valueOf(id)});
    }
    public int deleteTeacher(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("TeacherTable", "id=?", new String[]{String.valueOf(id)});
    }
    public Cursor showData() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME, null);
        return cursor;
    }
}
