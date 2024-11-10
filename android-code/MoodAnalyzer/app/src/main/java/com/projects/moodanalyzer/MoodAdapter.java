package com.projects.moodanalyzer;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.projects.moodanalyzer.models.MoodModel;

import java.util.List;

public class MoodAdapter extends ArrayAdapter<MoodModel> {

    private Context context;
    private List<MoodModel> moodList;

    public MoodAdapter(Context context, List<MoodModel> moods) {
        super(context, 0, moods);
        this.context = context;
        this.moodList = moods;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // Get the data item for this position
        MoodModel mood = getItem(position);

        // Check if an existing view is being reused, otherwise inflate the view
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.list_item_mood, parent, false);
        }

        // Lookup view for data population
        TextView tvTime = convertView.findViewById(R.id.tv_time);
        TextView tvAngry = convertView.findViewById(R.id.tv_angry);
        TextView tvHappy = convertView.findViewById(R.id.tv_happy);
        TextView tvSad = convertView.findViewById(R.id.tv_sad);
        TextView tvSurprise = convertView.findViewById(R.id.tv_surprise);
        TextView tvFear = convertView.findViewById(R.id.tv_fear);
        TextView tvDisgust = convertView.findViewById(R.id.tv_disgust);
        TextView tvNeutral = convertView.findViewById(R.id.tv_neutral);

        // Populate the data into the template view using the MoodModel object
        tvTime.setText("Time: " + mood.getCreatedAt().substring(0, mood.getCreatedAt().length() - 3));
        tvAngry.setText("Angry: " + mood.getAngry());
        tvHappy.setText("Happy: " + mood.getHappy());
        tvSad.setText("Sad: " + mood.getSad());
        tvSurprise.setText("Surprise: " + mood.getSurprise());
        tvFear.setText("Fear: " + mood.getFear());
        tvDisgust.setText("Disgust: " + mood.getDisgust());
        tvNeutral.setText("Neutral: " + mood.getNeutral());

        // Return the completed view to render on screen
        return convertView;
    }
}
