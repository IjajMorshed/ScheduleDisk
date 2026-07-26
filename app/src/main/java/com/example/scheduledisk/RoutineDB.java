package com.example.scheduledisk;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.HashSet;
import java.util.Set;

public class RoutineDB extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Routine.db";
    private static final int DATABASE_VERSION = 21;
    private static final String TABLE_NAME = "routine_table";

    private static final String COL_BATCH = "batch";
    private static final String COL_DAY = "day";
    private static final String COL_TIME = "time";
    private static final String COL_DATA = "data";

    private final Context context;

    public RoutineDB(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_BATCH + " TEXT, " +
                COL_DAY + " TEXT, " +
                COL_TIME + " TEXT, " +
                COL_DATA + " TEXT, " +
                "PRIMARY KEY (" + COL_BATCH + ", " + COL_DAY + ", " + COL_TIME + "))";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public void addRoutineProfile(String batchNo) {
        if (batchNo == null || batchNo.trim().isEmpty()) return;

        String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu"};
        String[] times = {
                "8:00-8:30", "8:30-9:00", "9:00-9:30", "9:30-10:00",
                "10:00-10:30", "10:30-11:00", "11:00-11:30", "11:30-12:00",
                "12:00-12:30", "12:30-1:00", "1:00-1:30", "1:30-2:00",
                "2:00-2:30", "2:30-3:00", "3:00-3:30"
        };

        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            for (String day : days) {
                for (String time : times) {
                    ContentValues values = new ContentValues();
                    values.put(COL_BATCH, batchNo.trim());
                    values.put(COL_DAY, day);
                    values.put(COL_TIME, time);
                    values.put(COL_DATA, "");

                    db.insertWithOnConflict(TABLE_NAME, null, values, SQLiteDatabase.CONFLICT_IGNORE);
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public void renameRoutineProfile(String oldBatchNo, String newBatchNo) {
        if (oldBatchNo == null || newBatchNo == null) return;

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_BATCH, newBatchNo.trim());

        db.update(TABLE_NAME, values, COL_BATCH + "=?", new String[]{oldBatchNo.trim()});
    }

    public void deleteRoutineProfile(String batchNo) {
        if (batchNo == null) return;

        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, COL_BATCH + "=?", new String[]{batchNo.trim()});
    }

    public void save(String batch, String day, String time, String data) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_BATCH, batch.trim());
        values.put(COL_DAY, day.trim());
        values.put(COL_TIME, time.trim());
        values.put(COL_DATA, data.trim());

        db.insertWithOnConflict(TABLE_NAME, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public String get(String batch, String day, String time) {
        SQLiteDatabase db = this.getReadableDatabase();
        String result = "";
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_DATA + " FROM " + TABLE_NAME + " WHERE " +
                        COL_BATCH + "=? AND " + COL_DAY + "=? AND " + COL_TIME + "=?",
                new String[]{batch.trim(), day.trim(), time.trim()}
        );

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                result = cursor.getString(0);
            }
            cursor.close();
        }
        return result == null ? "" : result;
    }

    public String getConflictRoutine(String currentBatch, String day, String time, String teacher, String room) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_BATCH + ", " + COL_DATA + " FROM " + TABLE_NAME +
                        " WHERE " + COL_DAY + "=? AND " + COL_TIME + "=? AND " + COL_BATCH + "!=?",
                new String[]{day.trim(), time.trim(), currentBatch.trim()}
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                String otherBatch = cursor.getString(0);
                String cellData = cursor.getString(1);

                if (cellData != null && !cellData.isEmpty()) {
                    String[] parts = cellData.split("\n");
                    if (parts.length >= 3) {
                        String assignedTeacher = parts[1].trim();
                        String assignedRoom = parts[2].trim();

                        if (assignedTeacher.equalsIgnoreCase(teacher.trim())) {
                            cursor.close();
                            return "Teacher (" + teacher + ") is already booked in " + otherBatch;
                        }
                        if (assignedRoom.equalsIgnoreCase(room.trim())) {
                            cursor.close();
                            return "Classroom (" + room + ") is already booked in " + otherBatch;
                        }
                    }
                }
            }
            cursor.close();
        }
        return null;
    }

    /**
     * Calculates total unique assigned course credits in this batch.
     */
    public float getTotalCreditsForRoutine(String batchName) {

        if (batchName == null || batchName.trim().isEmpty())
            return 0f;

        Set<String> uniqueCourses = new HashSet<>();

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + COL_DATA +
                        " FROM " + TABLE_NAME +
                        " WHERE " + COL_BATCH + "=?",
                new String[]{batchName.trim()}
        );

        while (cursor.moveToNext()) {

            String data = cursor.getString(0);

            if (data != null && !data.trim().isEmpty()) {

                String[] parts = data.split("\n");

                if (parts.length > 0) {

                    String course = parts[0].trim();

                    if (!course.equals("+"))
                        uniqueCourses.add(course);
                }
            }
        }

        cursor.close();

        float totalCredits = 0f;

        CourseDB courseDB = new CourseDB(context);

        for (String course : uniqueCourses) {
            totalCredits += courseDB.getCourseCredit(course);
        }

        courseDB.close();

        return totalCredits;
    }

    public void resetRoutine(String batch) {
        deleteRoutineProfile(batch);
    }
}