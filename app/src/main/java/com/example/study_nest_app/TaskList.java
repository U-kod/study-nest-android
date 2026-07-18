package com.example.study_nest_app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class TaskList extends AppCompatActivity {

    RecyclerView recyclerView;
    FloatingActionButton btnAddTask;
    BottomNavigationView bottomNav;
    FirebaseFirestore db;
    FirebaseAuth fAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_list);
        SharedPreferences pref = getSharedPreferences("acc",MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putBoolean("login",true);
        editor.apply();
        recyclerView = findViewById(R.id.recyclerView);
        btnAddTask   = findViewById(R.id.btnAddTask);
        bottomNav    = findViewById(R.id.bottomNav);

        db    = FirebaseFirestore.getInstance();
        fAuth = FirebaseAuth.getInstance();

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Add task button
        btnAddTask.setOnClickListener(v -> {
            startActivity(new Intent(TaskList.this, CreateTask.class));
        });

        // Bottom navigation
          bottomNav.setSelectedItemId(R.id.nav_tasks);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_tasks) {
                return true;
            } else if (item.getItemId() == R.id.nav_quiz) {
                startActivity(new Intent(TaskList.this, QuizzList.class));
                return true;
            }
            return false;
        });

        loadTasks();
    }

    private void loadTasks() {
        String userId = fAuth.getCurrentUser().getUid();

        db.collection("tasks")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Task> taskList = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Task task = doc.toObject(Task.class);
                        task.setTaskId(doc.getId());
                        taskList.add(task);
                    }
                    TaskAdapter adapter = new TaskAdapter(taskList, TaskList.this);
                    recyclerView.setAdapter(adapter);

                    if (taskList.isEmpty()) {
                        Toast.makeText(TaskList.this, "No tasks yet!", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(TaskList.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }
}