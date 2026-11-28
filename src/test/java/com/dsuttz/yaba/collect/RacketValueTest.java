package com.dsuttz.yaba.collect;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RacketValueTest {

    private final Map<String, Long> prices = Map.of("xanax", 800_000L, "small first aid kit", 2_000L,
            "box of medical supplies", 30_000L, "bottle of beer", 900L);

    @Test
    void cashAndItems() {
        assertEquals(100_000_000L, RacketValue.value("$100,000,000", prices));
        assertEquals(25_000_000L, RacketValue.value("$25m daily", prices));
        assertEquals(8_000_000L, RacketValue.value("10x Xanax", prices));
        assertEquals(8_000_000L, RacketValue.value("10 x Xanax daily", prices));
        assertEquals(40_000L, RacketValue.value("20x Small First Aid Kits", prices));
        assertEquals(150_000L, RacketValue.value("5x Boxes of Medical Supplies", prices));
        assertNull(RacketValue.value("3x Mystery Thing", prices));
        assertEquals(500L * 45_000L, RacketValue.value("500x Points daily", Map.of("points", 45_000L)));
        assertNull(RacketValue.value("", prices));
    }

    @Test
    void parsesRacketsAndItems() throws Exception {
        var m = new ObjectMapper();
        var rk = CollectorService.parseRackets(m.readTree(
                "{\"rackets\":{\"SHD\":{\"name\":\"Arms Dealer\",\"level\":5,\"reward\":\"80x Glock 17\",\"created\":1,\"changed\":2,\"faction\":9357}}}"));
        assertEquals(1, rk.size());
        assertEquals("SHD", rk.get(0).code());
        assertEquals(5, rk.get(0).level());
        assertEquals(9357L, rk.get(0).factionId());
        var items = CollectorService.parseItemPrices(m.readTree(
                "{\"items\":{\"206\":{\"name\":\"Xanax\",\"market_value\":812345}}}"));
        assertEquals("Xanax", items.get(206L).getKey());
        assertEquals(812345L, items.get(206L).getValue());
        assertEquals(44_900L, CollectorService.cheapestPoint(m.readTree(
                "{\"pointsmarket\":{\"1\":{\"cost\":45500,\"quantity\":100,\"total_cost\":4550000},"
                + "\"2\":{\"cost\":44900,\"quantity\":20,\"total_cost\":898000}}}")));
        assertNull(CollectorService.cheapestPoint(m.readTree("{\"pointsmarket\":{}}")));
    }
}
