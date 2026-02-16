package com.om.fanout.sink;

import com.om.fanout.throttling.RateLimiter;
import java.util.Random;

public class RestSink implements Sink {
    private final String url;
    private final RateLimiter rateLimiter;
    private final Random random = new Random();

    public RestSink(String url, RateLimiter rateLimiter) {
        this.url = url;
        this.rateLimiter = rateLimiter;
    }

    @Override
    public String getName() {
        return "RestSink(" + url + ")";
    }

    @Override
    public void send(Object transformedData) {
        rateLimiter.acquire();
        // Simulate network latency (50-200ms)
        try {
            Thread.sleep(50 + random.nextInt(150));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Simulate random failure (1% chance)
        if (random.nextInt(100) < 1) {
            throw new RuntimeException("Simulated REST 500 Error");
        }

        // In real life: HttpClient.post(url, (String) transformedData);
    }

    @Override
    public void shutdown() {
        rateLimiter.shutdown();
    }
}
