package com.example.tyranomanager;

import jakarta.persistence.*;

@Entity

public class AudioData {

    @Id

    @GeneratedValue

    public Long id;

    public String sceneName;
    public String audioName;
    public int volume;
    public String type;
    public int appearanceNumber;

    public AudioData() {
    }

    AudioData(String sceneName, String audioName, int volume, String type, int appearanceNumber) {

        this.sceneName = sceneName;
        this.audioName = audioName;
        this.volume = volume;
        this.type = type;
        this.appearanceNumber = appearanceNumber;

    }
}
