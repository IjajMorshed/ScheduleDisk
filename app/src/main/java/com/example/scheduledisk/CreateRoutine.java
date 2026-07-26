package com.example.scheduledisk;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CreateRoutine extends AppCompatActivity {

    private GridLayout gridLayout;
    private Spinner routineSpinner;
    private Spinner remainingHoursSpinner;
    private TextView tvTotalCredits;
    private Button btnResetRoutine;
    private Button btnPrintPdf;

    private BatchDB batchDB;
    private RoutineDB db1;
    private TeacherDB teacherDB;
    private CourseDB courseDB;
    private ClassroomDB classroomDB;

    private ArrayList<String> batches;
    private ArrayList<String> teachers;
    private ArrayList<String> courses;
    private ArrayList<String> classrooms;

    private String selectedBatch = "";
    private String selectedRoutine = "";

    private int selectedRemainingCoursePosition = 0;

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private final String[] times = {
            "Day", "8:00-8:30", "8:30-9:00", "9:00-9:30", "9:30-10:00",
            "10:00-10:30", "10:30-11:00", "11:00-11:30", "11:30-12:00",
            "12:00-12:30", "12:30-1:00", "1:00-1:30", "1:30-2:00",
            "2:00-2:30", "2:30-3:00", "3:00-3:30"
    };
    private final String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_routine);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        initViews();
        initDatabaseHelpers();
        loadDropdownData();
        loadRoutineSpinner();
    }

    private void initViews() {
        gridLayout = findViewById(R.id.gridLayout);
        routineSpinner = findViewById(R.id.routineSpinner);
        remainingHoursSpinner = findViewById(R.id.remainingHoursSpinner);
        tvTotalCredits = findViewById(R.id.tvTotalCredits);
        btnResetRoutine = findViewById(R.id.btnResetRoutine);
        btnPrintPdf = findViewById(R.id.btnPrintPdf);

        if (btnPrintPdf != null) {
            btnPrintPdf.setOnClickListener(v -> showPdfExportOptions());
        }

        if (btnResetRoutine != null) {
            btnResetRoutine.setOnClickListener(v -> resetBatchRoutine());
        }

        if (gridLayout != null) {
            gridLayout.setColumnCount(times.length);
            gridLayout.setRowCount(days.length + 1);
        }

        if (routineSpinner != null) {
            routineSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    if (batches != null && !batches.isEmpty() && position < batches.size()) {
                        selectedBatch = batches.get(position).trim();
                        selectedRoutine = selectedBatch;

                        refreshGrid();
                        updateCreditSummary();
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });
            if (remainingHoursSpinner != null) {

                remainingHoursSpinner.setOnItemSelectedListener(
                        new AdapterView.OnItemSelectedListener() {

                            @Override
                            public void onItemSelected(AdapterView<?> parent,
                                                       View view,
                                                       int position,
                                                       long id) {

                                selectedRemainingCoursePosition = position;
                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> parent) {

                            }
                        }
                );
            }
        }
    }

    private void initDatabaseHelpers() {
        batchDB = new BatchDB(this);
        db1 = new RoutineDB(this);
        teacherDB = new TeacherDB(this);
        courseDB = new CourseDB(this);
        classroomDB = new ClassroomDB(this);
    }

    private void loadDropdownData() {
        batches = new ArrayList<>();
        teachers = new ArrayList<>();
        courses = new ArrayList<>();
        classrooms = new ArrayList<>();

        // Load Batches safely
        Cursor cursor = null;
        try {
            cursor = batchDB.showData();
            while (cursor != null && cursor.moveToNext()) {
                String val = cursor.getString(1);
                if (val != null) batches.add(val.trim());
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading batches", Toast.LENGTH_SHORT).show();
        } finally {
            if (cursor != null) cursor.close();
        }

        // Load Teachers safely
        try {
            cursor = teacherDB.showData();
            while (cursor != null && cursor.moveToNext()) {
                String val = cursor.getString(2);
                if (val != null) teachers.add(val.trim());
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading teachers", Toast.LENGTH_SHORT).show();
        } finally {
            if (cursor != null) cursor.close();
        }

        // Load Courses safely
        // Load Courses safely
        // Load Courses safely
        try {
            cursor = courseDB.showData();

            while (cursor != null && cursor.moveToNext()) {

                // 0 = id
                // 1 = CourseName
                // 2 = CourseCode
                // 3 = Credit

                String val = cursor.getString(2); // Course Code

                if (val != null) {
                    courses.add(val.trim());
                }
            }

        } catch (Exception e) {

            Toast.makeText(this,
                    "Error loading courses",
                    Toast.LENGTH_SHORT).show();

        } finally {

            if (cursor != null)
                cursor.close();
        }

        // Load Classrooms safely
        try {
            cursor = classroomDB.showData();
            while (cursor != null && cursor.moveToNext()) {
                String val = cursor.getString(1);
                if (val != null) classrooms.add(val.trim());
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading classrooms", Toast.LENGTH_SHORT).show();
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    private void loadRoutineSpinner() {
        if (routineSpinner == null) return;

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                batches
        );
        routineSpinner.setAdapter(adapter);

        if (!batches.isEmpty()) {
            selectedBatch = batches.get(0).trim();
            selectedRoutine = selectedBatch;
            db1.addRoutineProfile(selectedRoutine);
            refreshGrid();
            updateCreditSummary();
        } else {
            selectedRoutine = "";
            selectedBatch = "";
        }
    }

    private float getAllocatedHoursForCourse(String batch, String courseName) {
        int slotCount = 0;
        for (String day : days) {
            for (int i = 1; i < times.length; i++) {
                String slotData = db1.get(batch, day, times[i]);
                if (slotData != null && !slotData.isEmpty()) {
                    String[] parts = slotData.split("\n");
                    if (parts.length > 0 && parts[0].trim().equalsIgnoreCase(courseName.trim())) {
                        slotCount++;
                    }
                }
            }
        }
        return slotCount * 0.5f;
    }

    private void updateCreditSummary() {
        if (selectedRoutine == null || selectedRoutine.isEmpty()) return;

        // Passed courseDB directly to avoid helper instantiation recursion
        float totalRoutineCredits =
                db1.getTotalCreditsForRoutine(selectedRoutine);
        if (tvTotalCredits != null) {
            tvTotalCredits.setText("Total Credits: " + totalRoutineCredits);
        }

        if (remainingHoursSpinner != null) {
            List<String> hoursSummary = new ArrayList<>();

            for (String course : courses) {
                float maxHours = courseDB.getCourseCredit(course);
                float allocated = getAllocatedHoursForCourse(selectedRoutine, course);
                float remaining = maxHours - allocated;

                hoursSummary.add(course + ": " + (remaining < 0 ? 0 : remaining) + "/" + maxHours + " hr left");
            }

            if (hoursSummary.isEmpty()) {
                hoursSummary.add("No Courses");
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_spinner_dropdown_item,
                    hoursSummary
            );

            remainingHoursSpinner.setAdapter(adapter);


// Restore previously selected course
            if (selectedRemainingCoursePosition < hoursSummary.size()) {

                remainingHoursSpinner.setSelection(
                        selectedRemainingCoursePosition
                );

            }
        }
    }

    private void refreshGrid() {
        if (gridLayout == null) return;
        gridLayout.removeAllViews();
        if (selectedRoutine == null || selectedRoutine.isEmpty()) return;

        for (String t : times) {
            addCard(t, false, null, null);
        }

        for (String day : days) {
            addCard(day, false, null, null);

            for (int i = 1; i < times.length; i++) {
                String time = times[i];
                String saved = db1.get(selectedRoutine, day, time);
                addCard((saved == null || saved.isEmpty()) ? "+" : saved, true, day, time);
            }
        }
    }

    private void addCard(String text, boolean clickable, String day, String time) {
        CardView card = new CardView(this);
        card.setRadius(18);
        card.setCardElevation(6);
        card.setUseCompatPadding(true);

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 320;
        params.height = 220;
        params.setMargins(6, 6, 6, 6);
        card.setLayoutParams(params);

        TextView tv = new TextView(this);
        tv.setText(text != null ? text : "+");
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(Color.BLACK);
        tv.setPadding(10, 10, 10, 10);
        tv.setTextSize(11);

        CardView.LayoutParams textParams = new CardView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        tv.setLayoutParams(textParams);
        card.addView(tv);

        if (clickable) {
            card.setOnClickListener(v -> showEditCellDialog(tv, day, time));
        }

        gridLayout.addView(card);
    }

    private void showEditCellDialog(TextView cell, String day, String time) {
        if (courses.isEmpty() || teachers.isEmpty() || classrooms.isEmpty()) {
            Toast.makeText(this, "Please add Courses, Teachers, and Classrooms first", Toast.LENGTH_SHORT).show();
            return;
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 30, 40, 10);

        LinearLayout.LayoutParams spinnerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        spinnerParams.setMargins(0, 15, 0, 15);

        Spinner course = new Spinner(this);
        course.setLayoutParams(spinnerParams);
        course.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, courses));

        Spinner teacher = new Spinner(this);
        teacher.setLayoutParams(spinnerParams);
        teacher.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, teachers));

        Spinner classroom = new Spinner(this);
        classroom.setLayoutParams(spinnerParams);
        classroom.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, classrooms));

        layout.addView(course);
        layout.addView(teacher);
        layout.addView(classroom);

        new AlertDialog.Builder(this)
                .setTitle(selectedRoutine + " (" + day + " - " + time + ")")
                .setView(layout)
                .setPositiveButton("Save", (d, w) -> {
                    if (course.getSelectedItem() == null || teacher.getSelectedItem() == null || classroom.getSelectedItem() == null) return;

                    String selectedCourseStr = course.getSelectedItem().toString().trim();
                    float credit = courseDB.getCourseCredit(selectedCourseStr);

                    Toast.makeText(
                            this,
                            selectedCourseStr + " Credit = " + credit,
                            Toast.LENGTH_LONG
                    ).show();
                    String selectedTeacherStr = teacher.getSelectedItem().toString().trim();
                    String selectedClassroomStr = classroom.getSelectedItem().toString().trim();

                    String conflictMessage = db1.getConflictRoutine(selectedRoutine, day, time, selectedTeacherStr, selectedClassroomStr);
                    if (conflictMessage != null) {
                        new AlertDialog.Builder(CreateRoutine.this)
                                .setTitle("Allocation Conflict Error")
                                .setMessage("Cannot save slot!\n" + conflictMessage + " on " + day + " at " + time + ".")
                                .setPositiveButton("OK", null)
                                .show();
                        return;
                    }

                    float maxAllowedHours = courseDB.getCourseCredit(selectedCourseStr);
                    float currentAllocatedHours = getAllocatedHoursForCourse(selectedRoutine, selectedCourseStr);

                    String currentSlotData = db1.get(selectedRoutine, day, time);
                    boolean isAlreadyThisCourse = currentSlotData != null && !currentSlotData.isEmpty() &&
                            currentSlotData.split("\n")[0].trim().equalsIgnoreCase(selectedCourseStr);

                    float addition = isAlreadyThisCourse ? 0.0f : 0.5f;

                    if ((currentAllocatedHours + addition) > maxAllowedHours) {
                        new AlertDialog.Builder(CreateRoutine.this)
                                .setTitle("Credit Limit Exceeded")
                                .setMessage("Cannot add slot!\n" + selectedCourseStr + " has a limit of " + maxAllowedHours +
                                        " hours. Already allocated: " + currentAllocatedHours + " hours.")
                                .setPositiveButton("OK", null)
                                .show();
                        return;
                    }

                    String data = selectedCourseStr + "\n" + selectedTeacherStr + "\n" + selectedClassroomStr;
                    db1.save(selectedRoutine, day, time, data);
                    cell.setText(data);

                    updateCreditSummary();
                })
                .setNeutralButton("Reset", (d, w) -> {
                    db1.save(selectedRoutine, day, time, "");
                    cell.setText("+");
                    updateCreditSummary();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void resetBatchRoutine() {
        if (selectedBatch == null || selectedBatch.isEmpty()) return;

        new AlertDialog.Builder(this)
                .setTitle("Reset Routine")
                .setMessage("Reset the entire routine for " + selectedBatch + "?")
                .setPositiveButton("Reset", (dialog, which) -> {
                    db1.resetRoutine(selectedBatch);
                    refreshGrid();
                    updateCreditSummary();
                    Toast.makeText(this, selectedBatch + " routine has been reset.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showPdfExportOptions() {
        String[] options = {"Current Batch PDF", "Combined Batches PDF"};

        new AlertDialog.Builder(this)
                .setTitle("Select PDF Export Mode")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        if (selectedRoutine == null || selectedRoutine.isEmpty()) {
                            Toast.makeText(this, "Select a batch first", Toast.LENGTH_SHORT).show();
                        } else {
                            executePdfTask(() -> exportSingleRoutinePDF(selectedRoutine));
                        }
                    } else if (which == 1) {
                        if (batches == null || batches.isEmpty()) {
                            Toast.makeText(this, "No batches available", Toast.LENGTH_SHORT).show();
                        } else {
                            showBatchSelectionDialog();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showBatchSelectionDialog() {
        boolean[] checked = new boolean[batches.size()];
        ArrayList<String> selected = new ArrayList<>();

        new AlertDialog.Builder(this)
                .setTitle("Select Batches for Combined PDF")
                .setMultiChoiceItems(batches.toArray(new String[0]), checked, (dialog, which, isChecked) -> {
                    if (isChecked) {
                        selected.add(batches.get(which));
                    } else {
                        selected.remove(batches.get(which));
                    }
                })
                .setPositiveButton("Print PDF", (dialog, which) -> {
                    if (selected.isEmpty()) {
                        Toast.makeText(this, "Select at least one batch", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    executePdfTask(() -> exportMultipleRoutinePDF(selected));
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void executePdfTask(Runnable task) {
        Toast.makeText(this, "Generating PDF...", Toast.LENGTH_SHORT).show();
        executorService.execute(task);
    }

    private void exportSingleRoutinePDF(String routineName) {
        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();
        paint.setTextSize(10);
        paint.setAntiAlias(true);

        int cellWidth = 85;
        int cellHeight = 80;
        int startX = 40;

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(1400, 900, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        int currentY = drawPdfHeader(canvas, routineName, startX, paint);

        for (String day : days) {
            if (currentY + cellHeight > 820) {
                pdfDocument.finishPage(page);
                pageInfo = new PdfDocument.PageInfo.Builder(1400, 900, pdfDocument.getPages().size() + 1).create();
                page = pdfDocument.startPage(pageInfo);
                canvas = page.getCanvas();
                currentY = drawPdfHeader(canvas, routineName + " (Contd.)", startX, paint);
            }

            paint.setStyle(Paint.Style.STROKE);
            canvas.drawRect(startX, currentY, startX + cellWidth, currentY + cellHeight, paint);

            paint.setStyle(Paint.Style.FILL);
            canvas.drawText(day, startX + 10, currentY + 35, paint);

            int i = 1;
            while (i < times.length) {
                String current = db1.get(routineName, day, times[i]);
                if (current == null) current = "";
                int span = 1;

                if (!current.isEmpty()) {
                    while (i + span < times.length) {
                        String next = db1.get(routineName, day, times[i + span]);
                        if (current.equals(next)) {
                            span++;
                        } else {
                            break;
                        }
                    }
                }

                int x = startX + (i * cellWidth);
                int mergedWidth = cellWidth * span;

                paint.setStyle(Paint.Style.STROKE);
                canvas.drawRect(x, currentY, x + mergedWidth, currentY + cellHeight, paint);

                paint.setStyle(Paint.Style.FILL);
                if (current.isEmpty()) {
                    canvas.drawText("+", x + (mergedWidth / 2) - 3, currentY + 35, paint);
                } else {
                    String[] lines = current.split("\n");
                    int textY = currentY + 18;
                    for (String line : lines) {
                        canvas.drawText(line, x + 10, textY, paint);
                        textY += 15;
                    }
                }
                i += span;
            }
            currentY += cellHeight;
        }

        pdfDocument.finishPage(page);
        savePdfToStorage(pdfDocument, routineName + "_Routine.pdf");
    }

    private int drawPdfHeader(Canvas canvas, String title, int startX, Paint paint) {
        int startY = 50;

        paint.setTextSize(22);
        paint.setFakeBoldText(true);
        canvas.drawText("ScheduleDesk Routine", startX, startY, paint);

        startY += 35;
        paint.setTextSize(16);
        canvas.drawText("Batch : " + title, startX, startY, paint);

        startY += 40;
        paint.setTextSize(10);
        paint.setFakeBoldText(false);

        int cellWidth = 85;
        int cellHeight = 80;

        for (int i = 0; i < times.length; i++) {
            int x = startX + (i * cellWidth);
            paint.setStyle(Paint.Style.STROKE);
            canvas.drawRect(x, startY, x + cellWidth, startY + cellHeight, paint);

            paint.setStyle(Paint.Style.FILL);
            canvas.drawText(times[i], x + 5, startY + 25, paint);
        }

        return startY + cellHeight;
    }

    private void exportMultipleRoutinePDF(ArrayList<String> routineList) {
        PdfDocument pdf = new PdfDocument();
        Paint paint = new Paint();
        Paint textPaint = new Paint();

        textPaint.setTextSize(9);
        textPaint.setAntiAlias(true);

        int margin = 30;
        int dayWidth = 60;
        int batchWidth = 90;
        int cellWidth = 85;
        int cellHeight = 70;

        int totalWidth = margin * 2 + dayWidth + batchWidth + (times.length - 1) * cellWidth;
        int pageHeight = 1200;

        PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(totalWidth, pageHeight, 1).create();
        PdfDocument.Page page = pdf.startPage(info);
        Canvas canvas = page.getCanvas();

        int currentY = 40;

        Paint titlePaint = new Paint();
        titlePaint.setTextSize(20);
        titlePaint.setFakeBoldText(true);
        canvas.drawText("Combined Routine Schedule", margin, currentY, titlePaint);

        currentY += 40;

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.5f);

        int headerX = margin;
        canvas.drawRect(headerX, currentY, headerX + dayWidth, currentY + 35, paint);
        canvas.drawText("Day", headerX + 15, currentY + 22, textPaint);
        headerX += dayWidth;

        canvas.drawRect(headerX, currentY, headerX + batchWidth, currentY + 35, paint);
        canvas.drawText("Batch", headerX + 15, currentY + 22, textPaint);
        headerX += batchWidth;

        for (int i = 1; i < times.length; i++) {
            canvas.drawRect(headerX, currentY, headerX + cellWidth, currentY + 35, paint);
            canvas.drawText(times[i], headerX + 5, currentY + 22, textPaint);
            headerX += cellWidth;
        }

        currentY += 35;

        for (String day : days) {
            int totalDayHeight = routineList.size() * cellHeight;

            if (currentY + totalDayHeight > pageHeight - 50) {
                pdf.finishPage(page);
                info = new PdfDocument.PageInfo.Builder(totalWidth, pageHeight, pdf.getPages().size() + 1).create();
                page = pdf.startPage(info);
                canvas = page.getCanvas();
                currentY = 40;
            }

            paint.setStyle(Paint.Style.STROKE);
            canvas.drawRect(margin, currentY, margin + dayWidth, currentY + totalDayHeight, paint);

            paint.setStyle(Paint.Style.FILL);
            textPaint.setFakeBoldText(true);
            canvas.drawText(day, margin + 15, currentY + (totalDayHeight / 2) + 5, textPaint);
            textPaint.setFakeBoldText(false);

            int rowY = currentY;

            for (String batchName : routineList) {
                int batchX = margin + dayWidth;

                paint.setStyle(Paint.Style.STROKE);
                canvas.drawRect(batchX, rowY, batchX + batchWidth, rowY + cellHeight, paint);

                paint.setStyle(Paint.Style.FILL);
                canvas.drawText(batchName, batchX + 8, rowY + (cellHeight / 2) + 4, textPaint);

                int slotX = batchX + batchWidth;
                int timeIdx = 1;

                while (timeIdx < times.length) {
                    String currentData = db1.get(batchName, day, times[timeIdx]);
                    if (currentData == null) currentData = "";
                    int span = 1;

                    if (!currentData.isEmpty()) {
                        while (timeIdx + span < times.length) {
                            String nextData = db1.get(batchName, day, times[timeIdx + span]);
                            if (currentData.equals(nextData)) {
                                span++;
                            } else {
                                break;
                            }
                        }
                    }

                    int mergedWidth = cellWidth * span;

                    paint.setStyle(Paint.Style.STROKE);
                    canvas.drawRect(slotX, rowY, slotX + mergedWidth, rowY + cellHeight, paint);

                    if (!currentData.isEmpty()) {
                        paint.setStyle(Paint.Style.FILL);
                        String[] lines = currentData.split("\n");
                        int textY = rowY + 18;

                        for (String line : lines) {
                            canvas.drawText(line, slotX + 8, textY, textPaint);
                            textY += 14;
                        }
                    }

                    slotX += mergedWidth;
                    timeIdx += span;
                }
                rowY += cellHeight;
            }
            currentY += totalDayHeight;
        }

        pdf.finishPage(page);
        savePdfToStorage(pdf, "Combined_Routine.pdf");
    }

    private void savePdfToStorage(PdfDocument pdfDocument, String fileName) {
        try {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
            values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
            values.put(MediaStore.Downloads.IS_PENDING, 1);

            Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);

            if (uri != null) {
                try (OutputStream outputStream = getContentResolver().openOutputStream(uri)) {
                    if (outputStream != null) {
                        pdfDocument.writeTo(outputStream);
                    }
                }

                values.clear();
                values.put(MediaStore.Downloads.IS_PENDING, 0);
                getContentResolver().update(uri, values, null, null);

                mainHandler.post(() -> Toast.makeText(this, "PDF Saved Successfully", Toast.LENGTH_LONG).show());
            } else {
                mainHandler.post(() -> Toast.makeText(this, "Failed to create MediaStore entry", Toast.LENGTH_SHORT).show());
            }
        } catch (Exception e) {
            mainHandler.post(() -> Toast.makeText(this, "PDF Save Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
        } finally {
            pdfDocument.close();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();

        if (batchDB != null) batchDB.close();
        if (db1 != null) db1.close();
        if (teacherDB != null) teacherDB.close();
        if (courseDB != null) courseDB.close();
        if (classroomDB != null) classroomDB.close();
    }
}