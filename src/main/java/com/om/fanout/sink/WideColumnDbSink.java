package com.om.fanout.sink;

import com.om.fanout.throttling.RateLimiter;
import java.util.Random;

public class WideColumnDbSink implements Sink {
    private final String connection;
    private final RateLimiter rateLimiter;
    private final Random random = new Random();

    public WideColumnDbSink(String connection, RateLimiter rateLimiter) {
        this.connection = connection;
        this.rateLimiter = rateLimiter;
    }

    @Override
    public String getName() {
        return "DbSink(" + connection + ")";
    }

    @Override
    public void send(Object transformedData) {
        rateLimiter.acquire();
        try {
            Thread.sleep(30 + random.nextInt(100)); // DB Write
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        if (random.nextInt(100) < 1) {
            throw new RuntimeException("Simulated DB Timeout");
        }
    }

    @Override
    public void shutdown() {
        rateLimiter.shutdown();
    }
}
