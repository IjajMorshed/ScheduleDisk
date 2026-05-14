package com.example.scheduledisk;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.widget.Toast;

import androidx.annotation.Nullable;

public class CourseDB  extends SQLiteOpenHelper {
    private static final String DATABASE_NAME="ScheduleDisk";
    private static final String TABLE_NAME="CourseTable";
    private static final int VERSION_NO=16;
    private static final String ID="id";
    private static final String COURSE_NAME="CourseName";
    private static final String COURSE_CODE="CourseCode";
    private static final String CREDIT="Credit";
    private static final String CREATE_TABLE="CREATE TABLE "+TABLE_NAME+"("+ID+" INTEGER PRIMARY KEY AUTOINCREMENT,"+COURSE_NAME+" VARCHAR(50) NOT NULL ,"+COURSE_CODE+" varchar(10) UNIQUE NOT NULL,"+CREDIT+" VARCHAR(15) NOT NULL )";
    private static final String DROP_TABLE="DROP TABLE IF EXISTS "+TABLE_NAME;
    private Context context;
    public CourseDB(@Nullable Context context) {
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

    public long insertData(String course_name,String course_code,String credit) {
        SQLiteDatabase db= this.getWritableDatabase();
        ContentValues contentValues=new ContentValues();
        contentValues.put(COURSE_NAME,course_name);
        contentValues.put(COURSE_CODE,course_code);
        contentValues.put(CREDIT,credit);
        long rowid=db.insert(TABLE_NAME,null,contentValues);
        return rowid;

    }
    public int updateCourse(int id, String course_name, String course_code, String credit) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COURSE_NAME, course_name);
        values.put(COURSE_CODE, course_code);
        values.put(CREDIT, credit);
        return db.update(TABLE_NAME, values, "id=?", new String[]{String.valueOf(id)});
    }
    public int deleteCourse(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_NAME, "id=?", new String[]{String.valueOf(id)});
    }
    public Cursor showData() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME, null);
        return cursor;
    }
}
