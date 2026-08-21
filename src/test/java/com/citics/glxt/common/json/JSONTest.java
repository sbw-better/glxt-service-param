package com.citics.glxt.common.json;

import org.junit.Test;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class JSONTest {

    @Test
    public void compactJsonKeepsTheSameDataAndFieldOrder() throws Exception {
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("基金代码", "000001");
        source.put("记录", Arrays.asList("A", "B"));

        String prettyJson = JSON.marshal(source);
        String compactJson = JSON.marshalCompact(source);

        assertEquals(JSON.unmarshal(prettyJson, LinkedHashMap.class),
                JSON.unmarshal(compactJson, LinkedHashMap.class));
        assertEquals(compactJson,
                JSON.marshalCompact(JSON.unmarshal(prettyJson, LinkedHashMap.class)));
        assertTrue(compactJson.indexOf("基金代码") < compactJson.indexOf("记录"));
        assertFalse(compactJson.contains("\n"));
        assertTrue(compactJson.length() < prettyJson.length());
    }
}
