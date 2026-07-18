package com.example.study_nest_app;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class QuizzList extends AppCompatActivity {

    Button btnJava, btnPython, btnCpp, btnPhp, btnCsharp;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quizz_list);

        btnJava   = findViewById(R.id.btnJava);
        btnPython = findViewById(R.id.btnPython);
        btnCpp    = findViewById(R.id.btnCpp);
        btnPhp    = findViewById(R.id.btnPhp);
        btnCsharp = findViewById(R.id.btnCsharp);

        btnJava.setOnClickListener(v -> startQuiz("java"));
        btnPython.setOnClickListener(v -> startQuiz("python"));
        btnCpp.setOnClickListener(v -> startQuiz("c++"));
        btnPhp.setOnClickListener(v -> startQuiz("php"));
        btnCsharp.setOnClickListener(v -> startQuiz("c#"));
    }

    private void startQuiz(String subject) {
        Intent intent = new Intent(QuizzList.this, QuizzActivity.class);
        intent.putExtra("subject", subject);
        startActivity(intent);
    }
}