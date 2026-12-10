package com.hyeongjin.salealert.steam;

import com.hyeongjin.salealert.steam.service.GameSyncService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "steam.sync-on-startup", havingValue = "true")
public class GameSyncRunner implements ApplicationRunner {

    private final GameSyncService service;

    public GameSyncRunner(GameSyncService service) {
        this.service = service;
    }

    @Override
    public void run(ApplicationArguments args) {
        service.syncAll();
    }
}
