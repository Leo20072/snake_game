package com.example.snake;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // הסתרת הכותרת המובנית של אנדרואיד כדי שיהיה מסך מלא יותר
        try {
            this.getSupportActionBar().hide();
        } catch (NullPointerException e) {
            // במקרה שאין Action Bar
        }

        setContentView(R.layout.activity_main);
    }
}