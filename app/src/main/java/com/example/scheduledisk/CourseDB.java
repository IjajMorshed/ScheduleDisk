package com.example.scheduledisk;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class CourseDB extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ScheduleDisk.db";
    private static final String TABLE_NAME = "CourseTable";
    private static final int VERSION_NO = 17;

    private static final String ID = "id";
    private static final String COURSE_NAME = "CourseName";
    private static final String COURSE_CODE = "CourseCode";
    private static final String CREDIT = "Credit";

    private static final String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + " (" +
            ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COURSE_NAME + " VARCHAR(50) NOT NULL, " +
            COURSE_CODE + " VARCHAR(10) UNIQUE NOT NULL, " +
            CREDIT + " VARCHAR(15) NOT NULL" +
            ");";

    private static final String DROP_TABLE = "DROP TABLE IF EXISTS " + TABLE_NAME;

    public CourseDB(@Nullable Context context) {
        super(context, DATABASE_NAME, null, VERSION_NO);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL(DROP_TABLE);
        onCreate(db);
    }

    public long insertData(String courseName, String courseCode, String credit) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COURSE_NAME, courseName);
        contentValues.put(COURSE_CODE, courseCode);
        contentValues.put(CREDIT, credit);
        return db.insert(TABLE_NAME, null, contentValues);
    }

    public int updateCourse(int id, String courseName, String courseCode, String credit) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COURSE_NAME, courseName);
        values.put(COURSE_CODE, courseCode);
        values.put(CREDIT, credit);
        return db.update(TABLE_NAME, values, ID + "=?", new String[]{String.valueOf(id)});
    }

    public int deleteCourse(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_NAME, ID + "=?", new String[]{String.valueOf(id)});
    }

    public Cursor showData() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME, null);
    }

    /**
     * Looks up the numeric credit value associated with a specific course name.
     * Returns 0.0f if not found or if parsing fails.
     */
    public float getCourseCredit(String courseCode) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_NAME,
                new String[]{CREDIT},
                COURSE_CODE + "=?",
                new String[]{courseCode.trim()},
                null,
                null,
                null
        );

        float credit = 0f;

        if (cursor.moveToFirst()) {

            try {
                credit = Float.parseFloat(cursor.getString(0).trim());

            } catch (Exception e) {

                credit = 0f;
            }
        }

        cursor.close();

        return credit;
    }
}