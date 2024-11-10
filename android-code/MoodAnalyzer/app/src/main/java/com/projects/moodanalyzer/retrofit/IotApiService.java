package com.projects.moodanalyzer.retrofit;

import com.projects.moodanalyzer.models.MoodModel;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface IotApiService {


    @GET("/mood-detector/getMood.php")
    Call<List<MoodModel>> getMoodData(@Query("startTime") String startTime,
                                      @Query("endTime") String endTime);
}
