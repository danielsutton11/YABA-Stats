package com.dsuttz.yaba.collect;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TerritoryInfoParseTest {

    @Test
    void parsesTerritoryList() throws Exception {
        var j = new ObjectMapper().readTree("{\"territory\":[{\"id\":\"BAA\",\"sector\":6,\"size\":3,\"density\":1,"
                + "\"slots\":11,\"respect\":28,\"coordinates\":{\"x\":502.67,\"y\":297.33},"
                + "\"neighbors\":[\"PUB\",\"QUB\"]}],\"_metadata\":{\"links\":{\"next\":null}}}");
        var list = CollectorService.parseTerritoryInfo(j);
        assertEquals(1, list.size());
        assertEquals("BAA", list.get(0).code());
        assertEquals(28, list.get(0).respect());
        assertEquals(6, list.get(0).sector());
        assertEquals(java.util.List.of("PUB", "QUB"), list.get(0).neighbors());
        assertTrue(CollectorService.parseTerritoryInfo(new ObjectMapper().readTree("{}")).isEmpty());
    }
}
