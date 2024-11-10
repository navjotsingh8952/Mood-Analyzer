package com.projects.moodanalyzer.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
@AllArgsConstructor
public class MoodModel {
    private String id;
    private Integer angry, disgust, fear, happy, sad, surprise, neutral;
    private String createdAt;
}
