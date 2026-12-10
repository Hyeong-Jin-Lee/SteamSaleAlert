package com.hyeongjin.salealert.steam.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "game")
public class Game {

    @Id
    private Long appId;

    @Column(nullable = false, length = 500)
    private String name;

    protected Game() {}

    public Game(Long appId, String name) {
        this.appId = appId;
        this.name = name;
    }

    public Long getAppId() { return appId; }
    public String getName() { return name; }
}
