package com.om.fanout.model;

import java.util.Map;

public class Record {

    private String id;
    private Map<String, Object> payload;

    public Record() {
    }

    public Record(String id, Map<String, Object> payload) {
        this.id = id;
        this.payload = payload;
    }

    public String getId() {
        return id;
    }

    public Map<String, Object> getPayload() {
        return payload;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setPayload(Map<String, Object> payload) {
        this.payload = payload;
    }

    @Override
    public String toString() {
        return "Record{" +
                "id='" + id + '\'' +
                ", payload=" + payload +
                '}';
    }
}
