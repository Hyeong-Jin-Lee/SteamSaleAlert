package com.hyeongjin.salealert.steam;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SteamPriceClientTest {

    private final ObjectMapper om = new ObjectMapper();

    @Test
    void 유료_게임은_스팀이_주는_100배_스케일_그대로_파싱한다() throws Exception {
        JsonNode item = om.readTree("""
                {"success":true,"data":{"price_overview":{"currency":"KRW","initial":6480000,
                "final":6480000,"discount_percent":0,"initial_formatted":"","final_formatted":"₩ 64,800"}}}
                """);

        PriceResult result = SteamPriceClient.parse(1245620L, item);

        assertThat(result).isEqualTo(new PriceResult.Priced(1245620L, 6480000L, 6480000L, 0));
    }

    @Test
    void 무료_게임의_data_빈배열은_NoPrice로_처리한다() throws Exception {
        JsonNode item = om.readTree("{\"success\":true,\"data\":[]}");

        assertThat(SteamPriceClient.parse(730L, item)).isEqualTo(new PriceResult.NoPrice(730L));
    }

    @Test
    void success가_false면_Unavailable로_처리한다() throws Exception {
        JsonNode item = om.readTree("{\"success\":false}");

        assertThat(SteamPriceClient.parse(1L, item)).isEqualTo(new PriceResult.Unavailable(1L));
    }

    @Disabled("실제 스팀 API를 호출한다. 확인할 때만 @Disabled를 지우고 실행")
    @Test
    void 실제_스팀에서_유료_무료_게임을_함께_조회한다() {
        RestClient restClient = RestClient.builder().baseUrl("https://store.steampowered.com").build();
        SteamPriceClient client = new SteamPriceClient(restClient);

        Map<Long, PriceResult> results = client.fetchPrices(List.of(1245620L, 292030L, 730L));

        results.values().forEach(System.out::println);
        assertThat(results.get(1245620L)).isInstanceOf(PriceResult.Priced.class);
        assertThat(results.get(730L)).isInstanceOf(PriceResult.NoPrice.class);
    }
}