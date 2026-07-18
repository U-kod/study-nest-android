package com.example.study_nest_app;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class CreateTask extends AppCompatActivity {

    EditText etTitle, etDescription;
    Button btnPickDate, btnPickTime, btnAttachDoc, btnSaveTask;
    RadioGroup radioGroupStatus;
    SwitchCompat switchAlarm;
    TextView tvHeader;
    LinearLayout layoutReminderOptions;
    Spinner spinnerReminderOffset;
    FirebaseFirestore db;
    FirebaseAuth fAuth;

    String selectedDate = "";
    String selectedTime = "";
    String editTaskId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_task);

        etTitle               = findViewById(R.id.etTitle);
        etDescription         = findViewById(R.id.etDescription);
        btnPickDate           = findViewById(R.id.btnPickDate);
        btnPickTime           = findViewById(R.id.btnPickTime);
        btnAttachDoc          = findViewById(R.id.btnAttachDoc);
        btnSaveTask           = findViewById(R.id.btnSaveTask);
        radioGroupStatus      = findViewById(R.id.radioGroupStatus);
        switchAlarm           = findViewById(R.id.switchAlarm);
        tvHeader              = findViewById(R.id.tvHeader);
        layoutReminderOptions = findViewById(R.id.layoutReminderOptions);
        spinnerReminderOffset = findViewById(R.id.spinnerReminderOffset);

        db    = FirebaseFirestore.getInstance();
        fAuth = FirebaseAuth.getInstance();

        // Show/hide reminder options when switch toggled
        switchAlarm.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                layoutReminderOptions.setVisibility(View.VISIBLE);
            } else {
                layoutReminderOptions.setVisibility(View.GONE);
            }
        });

        // Check if editing existing task
        editTaskId = getIntent().getStringExtra("taskId");

        if (editTaskId != null) {
            tvHeader.setText("Edit Task");
            btnSaveTask.setText("Update Task");

            etTitle.setText(getIntent().getStringExtra("title"));
            etDescription.setText(getIntent().getStringExtra("description"));
            selectedDate = getIntent().getStringExtra("date");
            selectedTime = getIntent().getStringExtra("time");
            btnPickDate.setText(selectedDate);
            btnPickTime.setText(selectedTime);
            switchAlarm.setChecked(getIntent().getBooleanExtra("alarm", false));

            String status = getIntent().getStringExtra("status");
            if ("In Progress".equals(status)) {
                ((RadioButton) findViewById(R.id.rbInProgress)).setChecked(true);
            } else if ("Completed".equals(status)) {
                ((RadioButton) findViewById(R.id.rbCompleted)).setChecked(true);
            } else {
                ((RadioButton) findViewById(R.id.rbPending)).setChecked(true);
            }
        }

        // Date picker
        btnPickDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(CreateTask.this,
                    (view, y, m, d) -> {
                        selectedDate = d + "/" + (m + 1) + "/" + y;
                        btnPickDate.setText(selectedDate);
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        // Time picker
        btnPickTime.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new TimePickerDialog(CreateTask.this,
                    (view, h, min) -> {
                        selectedTime = h + ":" + String.format("%02d", min);
                        btnPickTime.setText(selectedTime);
                    },
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE), true).show();
        });

        // Attach doc
        btnAttachDoc.setOnClickListener(v ->
                Toast.makeText(CreateTask.this, "Attach doc coming soon!", Toast.LENGTH_SHORT).show());

        // Save or Update
        btnSaveTask.setOnClickListener(v -> {

            String title       = etTitle.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            boolean alarm      = switchAlarm.isChecked();

            int selectedId = radioGroupStatus.getCheckedRadioButtonId();
            String status;
            if (selectedId == R.id.rbInProgress) {
                status = "In Progress";
            } else if (selectedId == R.id.rbCompleted) {
                status = "Completed";
            } else {
                status = "Pending";
            }

            if (TextUtils.isEmpty(title)) {
                etTitle.setError("Title is required");
                return;
            }
            if (TextUtils.isEmpty(selectedDate)) {
                Toast.makeText(this, "Please pick a date", Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(selectedTime)) {
                Toast.makeText(this, "Please pick a time", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> task = new HashMap<>();
            task.put("title", title);
            task.put("description", description);
            task.put("status", status);
            task.put("date", selectedDate);
            task.put("time", selectedTime);
            task.put("alarm", alarm);
            task.put("userId", fAuth.getCurrentUser().getUid());

            if (editTaskId != null) {
                // UPDATE existing task
                db.collection("tasks").document(editTaskId)
                        .set(task)
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(this, "Task updated!", Toast.LENGTH_SHORT).show();
                            if (alarm) {
                                scheduleAlarm(title, selectedDate, selectedTime);
                            }
                            finish();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            } else {
                // CREATE new task
                db.collection("tasks")
                        .add(task)
                        .addOnSuccessListener(ref -> {
                            Toast.makeText(this, "Task saved!", Toast.LENGTH_SHORT).show();
                            if (alarm) {
                                scheduleAlarm(title, selectedDate, selectedTime);
                            }
                            finish();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }

    private void scheduleAlarm(String title, String date, String time) {
        String[] dateParts = date.split("/");
        String[] timeParts = time.split(":");

        int day    = Integer.parseInt(dateParts[0]);
        int month  = Integer.parseInt(dateParts[1]) - 1;
        int year   = Integer.parseInt(dateParts[2]);
        int hour   = Integer.parseInt(timeParts[0]);
        int minute = Integer.parseInt(timeParts[1]);

        int offsetMinutes = 0;
        int selectedOffset = spinnerReminderOffset.getSelectedItemPosition();
        switch (selectedOffset) {
            case 1: offsetMinutes = 5;  break;
            case 2: offsetMinutes = 10; break;
            case 3: offsetMinutes = 15; break;
            case 4: offsetMinutes = 30; break;
            case 5: offsetMinutes = 60; break;
        }

        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, day, hour, minute, 0);
        calendar.add(Calendar.MINUTE, -offsetMinutes);

        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("title", title);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                (int) System.currentTimeMillis(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(), pendingIntent);
            } else {
                Toast.makeText(this, "Please allow exact alarm permission in settings",
                        Toast.LENGTH_LONG).show();
            }
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(), pendingIntent);
        }

        Toast.makeText(this, "Reminder set!", Toast.LENGTH_SHORT).show();
    }
}