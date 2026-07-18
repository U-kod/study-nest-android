package com.example.study_nest_app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class QuizzResult extends AppCompatActivity {

    TextView tvScore, tvSubject;
    Button btnRetry, btnHome;
    String subject;
    int score, total;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quizz_result);

        tvScore   = findViewById(R.id.tvScore);
        tvSubject = findViewById(R.id.tvSubject);
        btnRetry  = findViewById(R.id.btnRetry);
        btnHome   = findViewById(R.id.btnHome);

        // Get data from QuizActivity
        score   = getIntent().getIntExtra("score", 0);
        total   = getIntent().getIntExtra("total", 0);
        subject = getIntent().getStringExtra("subject");

        // Show score
        tvScore.setText(score + "/" + total);
        tvSubject.setText(subject.toUpperCase() + " Quiz");

        // Try again — go back to same quiz
        btnRetry.setOnClickListener(v -> {
            Intent intent = new Intent(QuizzResult.this, QuizzActivity.class);
            intent.putExtra("subject", subject);
            startActivity(intent);
            finish();
        });

        // Go back to quiz list
        btnHome.setOnClickListener(v -> {
            startActivity(new Intent(QuizzResult.this, QuizzList.class));
            finish();
        });
    }
}