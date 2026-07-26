package com.example.scheduledisk;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.widget.Toast;

import androidx.annotation.Nullable;

public class BatchDB extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ScheduleDesk_Batch.db";
    private static final String TABLE_NAME = "BatchTable";
    private static final int VERSION_NO = 18;

    private static final String ID = "id";
    private static final String BATCH_NO = "BatchNo";
    private static final String SESSION = "Session";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_NAME + "(" +
                    ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    BATCH_NO + " VARCHAR(50) UNIQUE NOT NULL," +
                    SESSION + " VARCHAR(10) NOT NULL" +
                    ")";

    private static final String DROP_TABLE =
            "DROP TABLE IF EXISTS " + TABLE_NAME;

    private final Context context;

    public BatchDB(@Nullable Context context) {
        super(context, DATABASE_NAME, null, VERSION_NO);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            db.execSQL(CREATE_TABLE);
        } catch (Exception e) {
            if (context != null) {
                Toast.makeText(context, "Exception: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        try {
            db.execSQL(DROP_TABLE);
            onCreate(db);
        } catch (Exception e) {
            if (context != null) {
                Toast.makeText(context, "Exception: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    // INSERT DATA
    public long insertData(String batchNo, String session) {
        if (batchNo == null) return -1;

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(BATCH_NO, batchNo.trim());
        values.put(SESSION, session != null ? session.trim() : "");

        long rowId = db.insert(TABLE_NAME, null, values);

        // Automatically create routine profile
        if (rowId != -1) {
            RoutineDB routineDB = new RoutineDB(context);
            routineDB.addRoutineProfile(batchNo.trim());
            routineDB.close();
        }

        db.close();
        return rowId;
    }

    // SHOW ALL DATA
    public Cursor showData() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_NAME;
        return db.rawQuery(query, null);
    }

    // UPDATE DATA
    public int updateBatch(int id, String batchNo, String session) {
        if (batchNo == null) return 0;

        SQLiteDatabase db = this.getWritableDatabase();
        String oldBatch = "";

        Cursor cursor = db.query(
                TABLE_NAME,
                new String[]{BATCH_NO},
                ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null
        );

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                oldBatch = cursor.getString(0);
            }
            cursor.close();
        }

        ContentValues values = new ContentValues();
        values.put(BATCH_NO, batchNo.trim());
        values.put(SESSION, session != null ? session.trim() : "");

        int result = db.update(
                TABLE_NAME,
                values,
                ID + "=?",
                new String[]{String.valueOf(id)}
        );

        db.close();

        // If batch name changed, update corresponding routine records
        if (result > 0 && !oldBatch.trim().equalsIgnoreCase(batchNo.trim())) {
            RoutineDB routineDB = new RoutineDB(context);
            routineDB.renameRoutineProfile(oldBatch.trim(), batchNo.trim());
            routineDB.close();
        }

        return result;
    }

    // DELETE DATA + RELATED ROUTINE
    public int deleteBatch(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        String batchName = null;

        Cursor cursor = db.query(
                TABLE_NAME,
                new String[]{BATCH_NO},
                ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null
        );

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                batchName = cursor.getString(0);
            }
            cursor.close();
        }

        int result = db.delete(
                TABLE_NAME,
                ID + "=?",
                new String[]{String.valueOf(id)}
        );

        db.close();

        if (batchName != null) {
            RoutineDB routineDB = new RoutineDB(context);
            routineDB.deleteRoutineProfile(batchName.trim());
            routineDB.close();
        }

        return result;
    }
}