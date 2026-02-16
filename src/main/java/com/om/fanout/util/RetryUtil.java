package com.om.fanout.util;

import java.util.function.Supplier;

public class RetryUtil {
    public static <T> T retry(Supplier<T> task, int maxRetries) {
        // Retry logic
        return task.get();
    }
}
