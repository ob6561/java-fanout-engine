package com.om.fanout.sink;

import com.om.fanout.throttling.RateLimiter;
import java.util.Random;

public class MessageQueueSink implements Sink {
    private final String topic;
    private final RateLimiter rateLimiter;
    private final Random random = new Random();

    public MessageQueueSink(String topic, RateLimiter rateLimiter) {
        this.topic = topic;
        this.rateLimiter = rateLimiter;
    }

    @Override
    public String getName() {
        return "MqSink(" + topic + ")";
    }

    @Override
    public void send(Object transformedData) {
        rateLimiter.acquire();
        try {
            Thread.sleep(10 + random.nextInt(20)); // Very fast MQ
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        if (random.nextInt(100) < 1) {
            throw new RuntimeException("Simulated MQ Publication Failure");
        }
    }

    @Override
    public void shutdown() {
        rateLimiter.shutdown();
    }
}
