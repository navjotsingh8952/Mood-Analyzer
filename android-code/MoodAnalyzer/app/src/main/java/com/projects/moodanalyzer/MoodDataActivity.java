package com.projects.moodanalyzer;

import android.os.Bundle;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

public class MoodDataActivity extends AppCompatActivity {
    private ListView moodListView;
    private MoodAdapter moodAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mood_data);

        moodListView = findViewById(R.id.moodListView);

        // Initialize the adapter and set it to the ListView
        moodAdapter = new MoodAdapter(this, Constants.moodData);
        moodListView.setAdapter(moodAdapter);
    }
}