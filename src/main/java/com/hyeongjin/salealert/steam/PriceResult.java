package com.hyeongjin.salealert.steam;

public sealed interface PriceResult {

    long appId();

    /** 가격이 있는 게임. 금액은 스팀이 주는 그대로 ×100 정수다 (64,800원 → 6480000) */
    record Priced(long appId, long initial, long finalPrice, int discountPercent) implements PriceResult {}

    /** data가 빈 배열이거나 price_overview가 없는 게임 (무료, 가격 미정) */
    record NoPrice(long appId) implements PriceResult {}

    /** success가 false인 게임 (미출시, 지역 미판매, 삭제된 앱) */
    record Unavailable(long appId) implements PriceResult {}
}