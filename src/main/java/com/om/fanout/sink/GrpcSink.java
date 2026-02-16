package com.om.fanout.sink;

import com.om.fanout.throttling.RateLimiter;
import java.util.Random;

public class GrpcSink implements Sink {
    private final String endpoint;
    private final RateLimiter rateLimiter;
    private final Random random = new Random();

    public GrpcSink(String endpoint, RateLimiter rateLimiter) {
        this.endpoint = endpoint;
        this.rateLimiter = rateLimiter;
    }

    @Override
    public String getName() {
        return "GrpcSink(" + endpoint + ")";
    }

    @Override
    public void send(Object transformedData) {
        rateLimiter.acquire();
        try {
            Thread.sleep(20 + random.nextInt(50)); // Fast gRPC
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        if (random.nextInt(100) < 1) {
            throw new RuntimeException("Simulated gRPC UNAVAILABLE");
        }
    }

    @Override
    public void shutdown() {
        rateLimiter.shutdown();
    }
}
