
package com.om.fanout.transform;

import com.om.fanout.model.Record;
import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TransformerTest {

    @Test
    void testJsonTransformer() {
        Record record = new Record("1", Map.of("key", "value"));
        JsonTransformer transformer = new JsonTransformer();
        String result = (String) transformer.transform(record);
        assertTrue(result.contains("\"id\":\"1\""));
        assertTrue(result.contains("\"payload\":{\"key\":\"value\"}"));
    }

    @Test
    void testProtobufTransformer() {
        Record record = new Record("1", Map.of("key", "value"));
        ProtobufTransformer transformer = new ProtobufTransformer();
        byte[] result = (byte[]) transformer.transform(record);
        assertNotNull(result);
        assertTrue(result.length > 0);
        String s = new String(result, StandardCharsets.UTF_8);
        assertTrue(s.contains("proto:1"));
    }

    @Test
    void testXmlTransformer() {
        Record record = new Record("1", Map.of("key", "value"));
        XmlTransformer transformer = new XmlTransformer();
        String result = (String) transformer.transform(record);
        assertTrue(result.contains("<id>1</id>"));
        assertTrue(result.contains("<key>value</key>"));
    }

    @Test
    void testAvroTransformer() {
        Record record = new Record("1", Map.of("key", "value"));
        AvroTransformer transformer = new AvroTransformer();
        Map<String, Object> result = (Map<String, Object>) transformer.transform(record);
        assertEquals("1", result.get("key"));
        assertEquals(Map.of("key", "value"), result.get("value"));
    }
}
