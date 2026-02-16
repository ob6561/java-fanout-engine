package com.om.fanout.transform;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.om.fanout.model.Record;

public class JsonTransformer implements Transformer {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Object transform(Record record) {
        try {
            return objectMapper.writeValueAsString(record);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert record to JSON", e);
        }
    }
}
