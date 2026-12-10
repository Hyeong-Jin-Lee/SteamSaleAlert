package com.hyeongjin.salealert.steam;

import tools.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class SteamPriceClient {

    private static final int BATCH_SIZE = 100;
    private static final Logger log = LoggerFactory.getLogger(SteamPriceClient.class);

    private final RestClient restClient;

    public SteamPriceClient(RestClient steamRestClient) {
        this.restClient = steamRestClient;
    }

    /**
     * appId를 100개씩 묶어 조회한다.
     * 실패한 배치나 파싱에 실패한 항목은 결과에서 빠진다.
     * 호출한 쪽에서 (요청한 appId - 결과 키)로 누락분을 알 수 있다.
     */
    public Map<Long, PriceResult> fetchPrices(Collection<Long> appIds) {
        List<Long> ids = appIds.stream().distinct().toList();
        Map<Long, PriceResult> results = new HashMap<>();

        for (int i = 0; i < ids.size(); i += BATCH_SIZE) {
            List<Long> chunk = ids.subList(i, Math.min(i + BATCH_SIZE, ids.size()));
            results.putAll(fetchChunk(chunk));
        }
        return results;
    }

    private Map<Long, PriceResult> fetchChunk(List<Long> chunk) {
        String appIds = chunk.stream().map(String::valueOf).collect(Collectors.joining(","));

        JsonNode response;
        try {
            response = restClient.get()
                    .uri(uri -> uri.path("/api/appdetails")
                            .queryParam("appids", appIds)
                            .queryParam("filters", "price_overview")
                            .queryParam("cc", "kr")
                            .queryParam("l", "korean")
                            .build())
                    .retrieve()
                    .body(JsonNode.class);
        } catch (RestClientException e) {
            log.warn("스팀 가격 조회 실패. 배치 크기={}, 첫 appId={}", chunk.size(), chunk.get(0), e);
            return Map.of();
        }
        if (response == null) {
            return Map.of();
        }

        Map<Long, PriceResult> results = new HashMap<>();
        for (Long appId : chunk) {
            JsonNode item = response.get(String.valueOf(appId));
            if (item == null) {
                continue;
            }
            try {
                results.put(appId, parse(appId, item));
            } catch (RuntimeException e) {
                // 한 항목 때문에 배치 전체가 실패하지 않게 항목 단위로 가둔다
                log.warn("스팀 응답 파싱 실패. appId={}", appId, e);
            }
        }
        return results;
    }

    static PriceResult parse(long appId, JsonNode item) {
        if (!item.path("success").asBoolean(false)) {
            return new PriceResult.Unavailable(appId);
        }
        JsonNode data = item.path("data");
        JsonNode price = data.path("price_overview");
        if (!data.isObject() || price.isMissingNode()) {
            return new PriceResult.NoPrice(appId);
        }
        return new PriceResult.Priced(
                appId,
                price.path("initial").asLong(),
                price.path("final").asLong(),
                price.path("discount_percent").asInt());
    }
}