package com.example.tyranomanager;

import jakarta.persistence.*;

@Entity

public class CharacterAppearance {

    @Id

    @GeneratedValue

    public Long id;

    public String characterName;
    public String sceneName;
    public String status;
    public int posX;
    public int posY;
    public int width;
    public int height;
    public String imageUrl;

    public CharacterAppearance() {
    }

    CharacterAppearance(String characterName, String sceneName, String status, int posX, int posY, int width,
            int height, String imageUrl) {

        this.characterName = characterName;
        this.sceneName = sceneName;
        this.status = status;
        this.posX = posX;
        this.posY = posY;
        this.width = width;
        this.height = height;
        this.imageUrl = imageUrl;
    }
}
