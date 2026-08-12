package com.example.tyranomanager;

import jakarta.persistence.*;

@Entity
public class SceneMemo {

    @Id

    @GeneratedValue

    public Long id;

    public String sceneName;
    public String memo;

    public SceneMemo() {
    }

    SceneMemo(String sceneName, String memo) {

        this.sceneName = sceneName;
        this.memo = memo;
    }
}
