package com.example.flashcardck;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AchievementsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_achievements);

        // Back button
        ImageView back = findViewById(R.id.imageViewBack);
        if (back != null) {
            back.setOnClickListener(v -> finish());
        }

        // Get progress
        int studySessions = ProgressManager.get(this, "sessions_study");
        int flashcardSessions = ProgressManager.get(this, "sessions_flashcards");
        int testSessions = ProgressManager.get(this, "sessions_test");

        // Update UI for cards
        TextView txtStudyValue = findViewById(R.id.textViewStudyValue);
        TextView txtFlashValue = findViewById(R.id.textViewFlashcardValue);
        TextView txtTestValue = findViewById(R.id.textViewTestValue);

        if (txtStudyValue != null) {
            txtStudyValue.setText(String.valueOf(studySessions));
        }
        if (txtFlashValue != null) {
            txtFlashValue.setText(String.valueOf(flashcardSessions));
        }
        if (txtTestValue != null) {
            txtTestValue.setText(String.valueOf(testSessions));
        }
    }
}