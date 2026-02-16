package com.om.fanout.config;

import java.util.Map;

public class AppConfig {
    private InputConfig input;
    private Map<String, SinkConfig> sinks;

    public InputConfig getInput() {
        return input;
    }

    public void setInput(InputConfig input) {
        this.input = input;
    }

    public Map<String, SinkConfig> getSinks() {
        return sinks;
    }

    public void setSinks(Map<String, SinkConfig> sinks) {
        this.sinks = sinks;
    }

    @Override
    public String toString() {
        return "AppConfig{input=" + input + ", sinks=" + sinks + "}";
    }

    public static class InputConfig {
        private String filePath;

        public String getFilePath() {
            return filePath;
        }

        public void setFilePath(String filePath) {
            this.filePath = filePath;
        }

        @Override
        public String toString() {
            return "InputConfig{filePath='" + filePath + "'}";
        }

    }

    public static class SinkConfig {
        private String url;
        private String endpoint;
        private String topic;
        private String connection;
        private int rateLimit;

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getEndpoint() {
            return endpoint;
        }

        public void setEndpoint(String endpoint) {
            this.endpoint = endpoint;
        }

        public String getTopic() {
            return topic;
        }

        public void setTopic(String topic) {
            this.topic = topic;
        }

        public String getConnection() {
            return connection;
        }

        public void setConnection(String connection) {
            this.connection = connection;
        }

        public int getRateLimit() {
            return rateLimit;
        }

        public void setRateLimit(int rateLimit) {
            this.rateLimit = rateLimit;
        }

        @Override
        public String toString() {
            return "SinkConfig{url='" + url + "', endpoint='" + endpoint + "', topic='" + topic + "', rateLimit="
                    + rateLimit + "}";
        }

    }
}
