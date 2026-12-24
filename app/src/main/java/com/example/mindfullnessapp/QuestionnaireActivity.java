package com.example.mindfullnessapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class QuestionnaireActivity extends AppCompatActivity {

    private RadioGroup rgQuestion1, rgQuestion2;
    private Button btnSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_questionnaire);

        rgQuestion1 = findViewById(R.id.rg_question_1);
        rgQuestion2 = findViewById(R.id.rg_question_2);
        btnSubmit = findViewById(R.id.btn_submit);

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int selectedOption1 = rgQuestion1.getCheckedRadioButtonId();
                int selectedOption2 = rgQuestion2.getCheckedRadioButtonId();

                if (selectedOption1 == -1 || selectedOption2 == -1) {
                    // Ensure all questions are answered
                    Toast.makeText(QuestionnaireActivity.this, "Please answer all questions.", Toast.LENGTH_SHORT).show();
                } else {
                    RadioButton answer1 = findViewById(selectedOption1);
                    RadioButton answer2 = findViewById(selectedOption2);

                    String response1 = answer1.getText().toString();
                    String response2 = answer2.getText().toString();

                    // Calculate stress level based on answers
                    int score1 = getScoreFromResponse(response1);
                    int score2 = getScoreFromResponse(response2);
                    int totalScore = score1 + score2;

                    // Maximum score = 6 (3 + 3)
                    int stressPercentage = (int) ((totalScore / 6.0f) * 100);

                    // Pass the stress level back to ProgressActivity
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("stressLevel", stressPercentage);
                    setResult(RESULT_OK, resultIntent);
                    finish();  // End this activity and return to ProgressActivity
                }
            }
        });
    }

    private int getScoreFromResponse(String response) {
        switch (response) {
            case "Rarely":
                return 0;
            case "Sometimes":
                return 1;
            case "Often":
                return 2;
            case "Always":
                return 3;
            default:
                return 0;
        }
    }
}
