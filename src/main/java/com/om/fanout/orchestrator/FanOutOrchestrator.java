package com.om.fanout.orchestrator;

import com.om.fanout.ingestion.FileReaderService;
import com.om.fanout.ingestion.RecordParser;
import com.om.fanout.model.Record;
import com.om.fanout.sink.Sink;
import com.om.fanout.transform.Transformer;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

public class FanOutOrchestrator {
    private final FileReaderService fileReaderService;
    private final RecordParser recordParser;
    private final List<SinkHandler> sinkHandlers;
    private final ExecutorService executorService;
    private final BlockingQueue<Record> buffer;

    private final Semaphore concurrencyLimit;
    private final int maxConcurrency;

    // Metrics
    private final AtomicLong recordsProcessed = new AtomicLong(0);
    private final AtomicLong parseFailures = new AtomicLong(0);
    private final Map<String, AtomicLong> successCounts = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> failureCounts = new ConcurrentHashMap<>();
    private volatile boolean isRunning = true;

    public FanOutOrchestrator(FileReaderService fileReaderService,
            RecordParser recordParser,
            List<SinkHandler> sinkHandlers,
            int bufferSize,
            int maxConcurrency) {
        this.fileReaderService = fileReaderService;
        this.recordParser = recordParser;
        this.sinkHandlers = sinkHandlers;
        this.buffer = new ArrayBlockingQueue<>(bufferSize);
        this.concurrencyLimit = new Semaphore(maxConcurrency);
        this.maxConcurrency = maxConcurrency;
        // Java 21+ Virtual Threads
        this.executorService = Executors.newVirtualThreadPerTaskExecutor();

        // Init metrics
        for (SinkHandler sh : sinkHandlers) {
            successCounts.put(sh.sink.getName(), new AtomicLong(0));
            failureCounts.put(sh.sink.getName(), new AtomicLong(0));
        }
    }

    public void run(String filePath) {
        // Start Observability Thread
        ScheduledExecutorService metricsScheduler = Executors.newSingleThreadScheduledExecutor();
        metricsScheduler.scheduleAtFixedRate(this::printMetrics, 5, 5, TimeUnit.SECONDS);

        // Start Producer (Reader)

        Thread producerThread = new Thread(() -> {
            Stream<String> linesStream = null;
            try {
                linesStream = fileReaderService.read(filePath);
                if (linesStream == null) {
                    System.err.println("FileReaderService returned null stream!");
                    return;
                }
                final Stream<String> lines = linesStream;
                lines.forEach(line -> {

                    try {
                        Record record = recordParser.parse(line);
                        if (record != null) {
                            buffer.put(record); // Blocks if buffer full
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } catch (Exception e) {
                        parseFailures.incrementAndGet();
                        System.err.println("Error parsing/enqueueing record: " + e.getMessage());
                        e.printStackTrace();
                    }
                });

            } catch (Exception e) {
                System.err.println("Error reading file: " + e.getMessage());
                e.printStackTrace();
            } finally {
                if (linesStream != null) {
                    linesStream.close();
                }
                isRunning = false;
            }
        });

        producerThread.start();

        // Consumer Loop (in main thread or separate)
        try {
            while (isRunning || !buffer.isEmpty()) {
                Record record = buffer.poll(1, TimeUnit.SECONDS);
                if (record != null) {
                    concurrencyLimit.acquire(); // Backpressure if too many active tasks
                    executorService.submit(() -> processRecord(record));
                }
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            // Wait for all active tasks to complete
            System.out.println("Shutting down... Waiting for active tasks to complete...");
            while (concurrencyLimit.availablePermits() < maxConcurrency) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            // Shutdown logic
            shutdown(metricsScheduler);
        }
    }

    private void processRecord(Record record) {
        try {
            // Fan-out to all sinks in parallel (sub-tasks) or sequential?
            // "Use a thread pool ... to ensure sinks operate in parallel"
            // We are already in a Virtual Thread here. We can spawn more VTs or just
            // sequential if IO bound,
            // but for true parallelism per record, we should use StructuredConcurrency or
            // simulate it.
            // Given "Virtual Threads", doing sequential IO calls in a VT is fine as they
            // are non-blocking.
            // BUT doing them in parallel reduces latency for the single record.

            // Let's do parallel fan-out for this record using CompletableFuture or just
            // sequential loop if latency isn't critical.
            // Requirement says "ensure sinks operate in parallel".
            // So we should fan out in parallel.

            var futures = sinkHandlers.stream()
                    .map(handler -> CompletableFuture.runAsync(() -> {
                        processSink(handler, record);
                    }, executorService))
                    .toArray(CompletableFuture[]::new);

            CompletableFuture.allOf(futures).join();
            recordsProcessed.incrementAndGet();
        } catch (Exception e) {
            System.err.println("Error processing record " + record.getId() + ": " + e.getMessage());
            e.printStackTrace();
        } finally {
            concurrencyLimit.release();
        }

    }

    private void processSink(SinkHandler handler, Record record) {
        Object transformed = null;
        try {
            transformed = handler.transformer.transform(record);
        } catch (Exception e) {
            System.err.println("Transformation failed for sink " + handler.sink.getName() + ": " + e.getMessage());
            e.printStackTrace();
            failureCounts.get(handler.sink.getName()).incrementAndGet();
            return;
        }

        int retries = 3;

        while (retries > 0) {
            try {
                handler.sink.send(transformed);
                successCounts.get(handler.sink.getName()).incrementAndGet();
                return;
            } catch (Exception e) {
                retries--;
                if (retries == 0) {
                    failureCounts.get(handler.sink.getName()).incrementAndGet();
                    // System.err.println("Failed to send to " + handler.sink.getName() + ": " +
                    // e.getMessage());
                } else {
                    try {
                        Thread.sleep(100); // Backoff for retry
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }
    }

    private void printMetrics() {
        System.out.println("--- Status Update ---");
        System.out.println("Records Processed: " + recordsProcessed.get());
        System.out.println("Parse Failures: " + parseFailures.get());
        sinkHandlers.forEach(h -> {
            String name = h.sink.getName();
            long success = successCounts.get(name).get();
            long failure = failureCounts.get(name).get();
            System.out.println("Sink " + name + ": Success=" + success + ", Failure=" + failure);
        });
        System.out.println("Buffer Size: " + buffer.size());
        System.out.println("Active Threads: " + (maxConcurrency - concurrencyLimit.availablePermits()));
        System.out.println("---------------------");
    }

    private void shutdown(ScheduledExecutorService metricsScheduler) {

        metricsScheduler.shutdown();
        executorService.shutdown();
        sinkHandlers.forEach(h -> h.sink.shutdown());
        try {
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {

                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
        }
        printMetrics(); // Final stats
    }

    public record SinkHandler(Sink sink, Transformer transformer) {
    }
}
