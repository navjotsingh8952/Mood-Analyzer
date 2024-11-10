package com.projects.moodanalyzer;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.projects.moodanalyzer.models.MoodModel;
import com.projects.moodanalyzer.retrofit.IotApiService;
import com.projects.moodanalyzer.retrofit.RetrofitClient;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private Button startTimeButton, endTimeButton;
    private PieChart pieChart;

    private final Context context = MainActivity.this;

    private String startTime, endTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        String[] timeData = getLastTwoHoursTime();
        startTime = timeData[0];
        endTime = timeData[1];

        startTimeButton = findViewById(R.id.startTimeButton);
        endTimeButton = findViewById(R.id.endTimeButton);
        pieChart = findViewById(R.id.pieChart);

        startTimeButton.setText(startTime);
        endTimeButton.setText(endTime);

        startTimeButton.setOnClickListener(v -> openDateTimePicker(true));
        endTimeButton.setOnClickListener(v -> openDateTimePicker(false));
        findViewById(R.id.ivRefresh).setOnClickListener(v -> getDataFromServer(startTime, endTime));
        findViewById(R.id.cvDetailedData).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!Constants.moodData.isEmpty()) {
                    Intent intent = new Intent(context, MoodDataActivity.class);
                    startActivity(intent);
                } else {
                    Toast.makeText(context, "There is no data", Toast.LENGTH_SHORT).show();
                }

            }
        });

        getDataFromServer(startTime, endTime);


    }

    public static String[] getLastTwoHoursTime() {
        Calendar calendar = Calendar.getInstance();

        // Get current time as the end time
        String endTime = formatDateTime(calendar);

        // Subtract 2 hours from the current time for start time
        calendar.add(Calendar.HOUR_OF_DAY, -8);
        String startTime = formatDateTime(calendar);

        return new String[]{startTime, endTime};
    }

    private static String formatDateTime(Calendar calendar) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        return sdf.format(calendar.getTime());
    }

    // Method to open both Date and Time Picker Dialogs
    private void openDateTimePicker(boolean isStartTime) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        // Date Picker Dialog
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year1, month1, dayOfMonth1) -> {
            // Time Picker Dialog
            TimePickerDialog timePickerDialog = new TimePickerDialog(this, (timeView, hourOfDay, minuteOfHour) -> {
                // Combine Date and Time into full datetime string
                String formattedDateTime = formatDateTime(year1, month1, dayOfMonth1, hourOfDay, minuteOfHour);

                // Set the selected start or end time
                if (isStartTime) {
                    startTime = formattedDateTime;
                    startTimeButton.setText(formattedDateTime);
                } else {
                    endTime = formattedDateTime;
                    endTimeButton.setText(formattedDateTime);
                }
            }, hour, minute, true);

            // Show TimePicker after DatePicker
            timePickerDialog.show();
        }, year, month, dayOfMonth);

        // Show Date Picker
        datePickerDialog.show();
    }

    // Method to format the selected Date and Time into yyyy-MM-dd HH:mm:ss
    private String formatDateTime(int year, int month, int dayOfMonth, int hourOfDay, int minuteOfHour) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, year);
        calendar.set(Calendar.MONTH, month);
        calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
        calendar.set(Calendar.MINUTE, minuteOfHour);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        return sdf.format(calendar.getTime());
    }

    // Create pie chart with mood percentages
    private void setPieChartData(List<MoodModel> moodData) {
        float happyCount = 0, sadCount = 0,
                angryCount = 0, neutralCount = 0,
                disgustCount = 0, fearCount = 0,
                surpriseCount = 0, total;

        for (MoodModel mood : moodData) {
            happyCount += mood.getHappy();
            sadCount += mood.getSad();
            angryCount += mood.getAngry();
            neutralCount += mood.getNeutral();
            disgustCount += mood.getDisgust();
            fearCount += mood.getFear();
            surpriseCount += mood.getSurprise();
        }
        total = happyCount + sadCount + angryCount + neutralCount + disgustCount + fearCount + surpriseCount;
        ArrayList<PieEntry> pieEntries = new ArrayList<>();
        pieEntries.add(new PieEntry((happyCount / total) * 100, "Happy"));
        pieEntries.add(new PieEntry((sadCount / total) * 100, "Sad"));
        pieEntries.add(new PieEntry((angryCount / total) * 100, "Angry"));
        pieEntries.add(new PieEntry((neutralCount / total) * 100, "Neutral"));
        pieEntries.add(new PieEntry(((disgustCount + fearCount + surpriseCount) / total) * 100, "Others"));

        PieDataSet dataSet = new PieDataSet(pieEntries, "");
        dataSet.setColors(ColorTemplate.JOYFUL_COLORS);

        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.invalidate(); // Refresh chart
    }


    private void getDataFromServer(String startTime, String endTime) {
        startTime += ":00";
        endTime += ":00";
        IotApiService iotApiService = RetrofitClient.getIotApiService();
        Call<List<MoodModel>> call = iotApiService.getMoodData(startTime, endTime);
        Log.i("getDataFromServer", "Fetching data from " + startTime + " to " + endTime);
        call.enqueue(new Callback<List<MoodModel>>() {
            @Override
            public void onResponse(@NonNull Call<List<MoodModel>> call, @NonNull Response<List<MoodModel>> response) {
                List<MoodModel> moodModelList = response.body();
                Log.i("getDataFromServer", "onResponse: " + moodModelList.get(0).toString());
                Constants.moodData = moodModelList;
                // Set Pie Chart Data
                setPieChartData(moodModelList);
            }

            @Override
            public void onFailure(@NonNull Call<List<MoodModel>> call, @NonNull Throwable t) {
                Log.e("getDataFromServer", Objects.requireNonNull(t.getMessage()));
            }
        });
    }


}