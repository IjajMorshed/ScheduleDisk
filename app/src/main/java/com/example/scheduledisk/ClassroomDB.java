package com.example.scheduledisk;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.widget.Toast;

import androidx.annotation.Nullable;

public class ClassroomDB extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ScheduleDisk";
    private static final String TABLE_NAME = "ClassroomTable";
    private static final int VERSION_NO = 17;

    private static final String ID = "id";
    private static final String CLASSROOM_NAME = "ClassroomName";


    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_NAME + "(" +
                    ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    CLASSROOM_NAME + " VARCHAR(50) NOT NULL" +
                    ")";


    private static final String DROP_TABLE =
            "DROP TABLE IF EXISTS " + TABLE_NAME;


    private Context context;


    public ClassroomDB(@Nullable Context context) {
        super(context, DATABASE_NAME, null, VERSION_NO);
        this.context = context;
    }


    @Override
    public void onCreate(SQLiteDatabase db) {

        try {

            Toast.makeText(context, "OnCreate is called", Toast.LENGTH_SHORT).show();

            db.execSQL(CREATE_TABLE);

        } catch (Exception e) {

            Toast.makeText(context, "Exception " + e, Toast.LENGTH_SHORT).show();

        }
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        try {

            Toast.makeText(context, "OnUpgrade is called", Toast.LENGTH_SHORT).show();

            db.execSQL(DROP_TABLE);
            onCreate(db);

        } catch (Exception e) {

            Toast.makeText(context, "Exception " + e, Toast.LENGTH_SHORT).show();

        }
    }



    // INSERT DATA
    public long insertData(String classroom_name) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(CLASSROOM_NAME, classroom_name);


        return db.insert(TABLE_NAME, null, values);
    }



    // SHOW DATA
    public Cursor showData() {

        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM " + TABLE_NAME;

        return db.rawQuery(query, null);
    }



    // UPDATE DATA
    public int updateClassroom(int id, String classroom_name) {

        SQLiteDatabase db = this.getWritableDatabase();


        ContentValues values = new ContentValues();

        values.put(CLASSROOM_NAME, classroom_name);


        return db.update(
                TABLE_NAME,
                values,
                ID + "=?",
                new String[]{String.valueOf(id)}
        );
    }



    // DELETE DATA
    public int deleteClassroom(int id) {

        SQLiteDatabase db = this.getWritableDatabase();


        return db.delete(
                TABLE_NAME,
                ID + "=?",
                new String[]{String.valueOf(id)}
        );
    }

}