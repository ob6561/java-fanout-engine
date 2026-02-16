package com.om.fanout.ingestion;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.om.fanout.model.Record;

public class RecordParser {
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Record parse(String line) {
        try {
            return objectMapper.readValue(line, Record.class);
        } catch (JsonProcessingException e) {
            // Log error and return null or throw exception? For zero data loss, we must
            // track failures.
            throw new RuntimeException("Failed to parse record: " + line, e);
        }
    }
}
