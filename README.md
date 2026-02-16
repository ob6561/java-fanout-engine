# High-Throughput Fan-Out Engine

## Overview
A distributed data fan-out engine built in Java 25 (previewing Java 21+ features). It ingests data from a file source and distributes it to multiple sinks (REST, gRPC, MQ, DB) with different transformations.

## Architecture
1.  **Ingestion**: Streams file content line-by-line (Streaming I/O) to avoid loading the entire file into memory.
2.  **Backpressure**: Uses a constrained `BlockingQueue` and a `Semaphore` to limit the number of active records being processed, preventing OOM.
3.  **Concurrency**: Uses Java Virtual Threads (`Executors.newVirtualThreadPerTaskExecutor()`) to handle high-concurrency fan-out operations efficiently. Each record is processed in its own virtual thread, which then spawns sub-tasks for each sink.
4.  **Transformation**: Strategy pattern used to transform `Record` into JSON, Protobuf (simulated), XML, or Map (Avro/CQL).
5.  **Resilience**: Token Bucket Rate Limiting per sink. Retry logic with exponential backoff (simulated).

## Prerequisites
- Java 21+ (Tested on Java 25)
- Maven

## Setup & Run
1.  **Build**:
    ```bash
    mvn clean package
    ```
2.  **Run**:
    ```bash
    mvn exec:java
    ```
    Or manually:
    ```bash
    java -cp target/classes;target/dependency/* com.om.fanout.App
    ```

## Configuration
Configuration is in `src/main/resources/application.yaml`.

```yaml
input:
  filePath: "data/input.jsonl"
sinks:
  rest:
    rateLimit: 50
  # ...
```

## Design Decisions
- **Virtual Threads**: Chosen over `CompletableFuture` or Reactive approach for simpler code structure while maintaining high throughput for IO-bound operations (Sinks).
- **SnakeYAML**: Used for simple configuration loading.
- **Mock Sinks**: Simulated latency and random failures to demonstrate resilience.

## Assumptions
- Input file is in JSONL format.
- Sinks are simulated (just sleep and print).

