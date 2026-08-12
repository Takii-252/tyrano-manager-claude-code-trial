package com.example.tyranomanager;

import jakarta.persistence.*;

@Entity
public class DirectionMemo {

    @Id
    @GeneratedValue
    public Long id;

    public String title;
    public String tag;
    public String memo;
    public String imageUrl;

    public DirectionMemo() {
    }

    public DirectionMemo(String title, String tag, String memo, String imageUrl) {
        this.title = title;
        this.tag = tag;
        this.memo = memo;
        this.imageUrl = imageUrl;
    }
}
