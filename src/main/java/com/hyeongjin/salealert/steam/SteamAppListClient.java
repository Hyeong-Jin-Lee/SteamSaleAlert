package com.hyeongjin.salealert.steam;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import tools.jackson.databind.JsonNode;

@Component
public class SteamAppListClient {

    private static final Logger log = LoggerFactory.getLogger(SteamAppListClient.class);

    public record AppEntry(long appId, String name) {}

    private final RestClient restClient;
    private final String apiKey;

    public SteamAppListClient(@Value("${steam.api-key}") String apiKey) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(30));
        this.restClient = RestClient.builder()
                .baseUrl("https://api.steampowered.com")
                .requestFactory(factory)
                .build();
        this.apiKey = apiKey;
    }

    /** 페이지 단위로 handler에 넘긴다. 전체를 메모리에 쌓지 않는다. */
    public void fetchAll(Consumer<List<AppEntry>> pageHandler) {
        long lastAppId = 0;
        while (true) {
            final long cursor = lastAppId;
            JsonNode response = restClient.get()
                    .uri(uri -> uri.path("/IStoreService/GetAppList/v1/")
                            .queryParam("key", apiKey)
                            .queryParam("max_results", 50000)
                            .queryParam("include_games", true)
                            .queryParam("include_dlc", false)
                            .queryParam("last_appid", cursor)
                            .build())
                    .retrieve()
                    .body(JsonNode.class)
                    .path("response");

            List<AppEntry> page = new ArrayList<>();
            for (JsonNode app : response.path("apps")) {
                String name = app.path("name").asText("").trim();
                if (!name.isEmpty()) {
                    page.add(new AppEntry(app.path("appid").asLong(), name));
                }
            }
            if (!page.isEmpty()) pageHandler.accept(page);
            log.info("game list page fetched: {} apps, last_appid={}", page.size(), lastAppId);

            if (!response.path("have_more_results").asBoolean(false)) break;
            lastAppId = response.path("last_appid").asLong();
        }
    }
}