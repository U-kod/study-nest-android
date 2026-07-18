package com.example.study_nest_app;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class QuizzActivity extends AppCompatActivity {

    TextView tvQuestionNumber, tvTimer, tvQuestion;
    RadioGroup radioGroupOptions;
    RadioButton rbOption1, rbOption2, rbOption3, rbOption4;
    Button btnNext;

    // Quiz State Variables
    private List<Question> questionList;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private boolean isAnswerChecked = false;

    // Timer Variables
    private CountDownTimer countDownTimer;
    private static final long START_TIME_IN_MILLIS = 90000; // 90 seconds
    private long timeLeftInMillis = START_TIME_IN_MILLIS;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quizz); // Maps to your XML layout

        // Bind Views
        tvQuestionNumber  = findViewById(R.id.tvQuestionNumber);
        tvTimer           = findViewById(R.id.tvTimer);
        tvQuestion        = findViewById(R.id.tvQuestion);
        radioGroupOptions = findViewById(R.id.radioGroupOptions);
        rbOption1         = findViewById(R.id.rbOption1);
        rbOption2         = findViewById(R.id.rbOption2);
        rbOption3         = findViewById(R.id.rbOption3);
        rbOption4         = findViewById(R.id.rbOption4);
        btnNext           = findViewById(R.id.btnNext);

        String subject = getIntent().getStringExtra("subject");

        // Prepare Questions
        loadQuestions(subject);

        // Display First Question
        displayQuestion();

        // Start Countdown Timer
        startTimer();

        // Set action for Next button
        btnNext.setOnClickListener(v -> {
            if (!isAnswerChecked) {
                checkAnswer();
            } else {
                goToNextQuestion();
            }
        });
    }

    private void displayQuestion() {
        if (questionList == null || questionList.isEmpty()) {
            Toast.makeText(this, "No questions found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Reset options: clear selections, restore white backgrounds and default blue text
        radioGroupOptions.clearCheck();
        for (int i = 0; i < radioGroupOptions.getChildCount(); i++) {
            RadioButton rb = (RadioButton) radioGroupOptions.getChildAt(i);
            rb.setEnabled(true);
            rb.setBackgroundColor(android.graphics.Color.parseColor("#FFFFFF")); // Safe plain white
            rb.setTextColor(android.graphics.Color.parseColor("#1565C0")); // Deep blue
        }

        isAnswerChecked = false;
        btnNext.setText("Submit");

        // Set question data
        Question currentQuestion = questionList.get(currentQuestionIndex);
        tvQuestionNumber.setText("Question " + (currentQuestionIndex + 1) + "/" + questionList.size());
        tvQuestion.setText(currentQuestion.getQuestionText());
        rbOption1.setText(currentQuestion.getOption1());
        rbOption2.setText(currentQuestion.getOption2());
        rbOption3.setText(currentQuestion.getOption3());
        rbOption4.setText(currentQuestion.getOption4());
    }

    private void checkAnswer() {
        int selectedId = radioGroupOptions.getCheckedRadioButtonId();

        if (selectedId == -1) {
            Toast.makeText(this, "Please select an answer first!", Toast.LENGTH_SHORT).show();
            return;
        }

        isAnswerChecked = true;
        RadioButton selectedRadioButton = findViewById(selectedId);
        Question currentQuestion = questionList.get(currentQuestionIndex);

        String selectedAnswer = selectedRadioButton.getText().toString();
        String correctAnswer = currentQuestion.getCorrectAnswer();

        // Disable options to lock in choice
        for (int i = 0; i < radioGroupOptions.getChildCount(); i++) {
            radioGroupOptions.getChildAt(i).setEnabled(false);
        }

        // Apply visual feedback directly through code (No XML drawables needed!)
        if (selectedAnswer.equals(correctAnswer)) {
            score++;
            // Light Green background, Dark Green text
            selectedRadioButton.setBackgroundColor(android.graphics.Color.parseColor("#E8F5E9"));
            selectedRadioButton.setTextColor(android.graphics.Color.parseColor("#2E7D32"));
        } else {
            // Selected Wrong option: Light Red background, Dark Red text
            selectedRadioButton.setBackgroundColor(android.graphics.Color.parseColor("#FFEBEE"));
            selectedRadioButton.setTextColor(android.graphics.Color.parseColor("#C62828"));

            // Auto-highlight correct option: Light Green background, Dark Green text
            for (int i = 0; i < radioGroupOptions.getChildCount(); i++) {
                RadioButton rb = (RadioButton) radioGroupOptions.getChildAt(i);
                if (rb.getText().toString().equals(correctAnswer)) {
                    rb.setBackgroundColor(android.graphics.Color.parseColor("#E8F5E9"));
                    rb.setTextColor(android.graphics.Color.parseColor("#2E7D32"));
                }
            }
        }

        // Update action button text
        if (currentQuestionIndex < questionList.size() - 1) {
            btnNext.setText("Next");
        } else {
            btnNext.setText("Finish");
        }
    }

    private void goToNextQuestion() {
        if (currentQuestionIndex < questionList.size() - 1) {
            currentQuestionIndex++;
            displayQuestion();
        } else {
            finishQuiz();
        }
    }

    private void startTimer() {
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateTimerText();
            }

            @Override
            public void onFinish() {
                timeLeftInMillis = 0;
                updateTimerText();
                Toast.makeText(QuizzActivity.this, "Time's Up!", Toast.LENGTH_LONG).show();
                finishQuiz();
            }
        }.start();
    }

    private void updateTimerText() {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;
        String timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        tvTimer.setText(timeFormatted);

        // Timer flashes red when below 15 seconds
        if (timeLeftInMillis < 15000) {
            tvTimer.setTextColor(0xFFFF0000);
        } else {
            tvTimer.setTextColor(0xFF1565C0);
        }
    }

    private void finishQuiz() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        Toast.makeText(this, "Quiz finished! Score: " + score + "/" + questionList.size(), Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }

    // Mock data for immediate testing
    private void loadQuestions(String subject) {
        questionList = new ArrayList<>();
        if ("java".equalsIgnoreCase(subject)) {
            questionList.add(new Question("Which of the following is not a Java features?", "Dynamic", "Architecture Neutral", "Use of pointers", "Object-oriented", "Use of pointers"));
            questionList.add(new Question("What is the return type of the hashCode() method in the Object class?", "int", "Object", "long", "void", "int"));
        } else {
            questionList.add(new Question("What does HTML stand for?", "Hyper Text Markup Language", "High Text Machine Language", "Hyper Tabular Markup Language", "None of above", "Hyper Text Markup Language"));
            questionList.add(new Question("Which language is used for Android App development?", "Swift", "Java/Kotlin", "HTML", "CSS", "Java/Kotlin"));
        }
    }

    // Helper Model Class
    private static class Question {
        private final String questionText, option1, option2, option3, option4, correctAnswer;

        public Question(String qText, String o1, String o2, String o3, String o4, String correct) {
            this.questionText = qText;
            this.option1 = o1;
            this.option2 = o2;
            this.option3 = o3;
            this.option4 = o4;
            this.correctAnswer = correct;
        }

        public String getQuestionText() { return questionText; }
        public String getOption1() { return option1; }
        public String getOption2() { return option2; }
        public String getOption3() { return option3; }
        public String getOption4() { return option4; }
        public String getCorrectAnswer() { return correctAnswer; }
    }
}