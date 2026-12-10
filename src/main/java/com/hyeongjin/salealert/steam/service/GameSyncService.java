package com.hyeongjin.salealert.steam.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.hyeongjin.salealert.steam.SteamAppListClient;

@Service
public class GameSyncService {

    private final SteamAppListClient client;
    private final JdbcTemplate jdbc;

    public GameSyncService(SteamAppListClient client, JdbcTemplate jdbc) {
        this.client = client;
        this.jdbc = jdbc;
    }

    public void syncAll() {
        long start = System.currentTimeMillis();
        int[] total = {0};
        client.fetchAll(page -> {
            jdbc.batchUpdate(
                    "INSERT INTO game (app_id, name) VALUES (?, ?) "
                            + "ON DUPLICATE KEY UPDATE name = VALUES(name)",
                    page, 1000,
                    (ps, app) -> {
                        ps.setLong(1, app.appId());
                        ps.setString(2, app.name());
                    });
            total[0] += page.size();
        });
        System.out.printf("game sync done: %d apps, %d ms%n",
                total[0], System.currentTimeMillis() - start);
    }
}
