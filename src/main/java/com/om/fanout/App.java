package com.om.fanout;

import com.om.fanout.config.AppConfig;
import com.om.fanout.config.ConfigLoader;
import com.om.fanout.ingestion.FileReaderService;
import com.om.fanout.ingestion.RecordParser;
import com.om.fanout.orchestrator.FanOutOrchestrator;
import com.om.fanout.orchestrator.FanOutOrchestrator.SinkHandler;
import com.om.fanout.sink.*;
import com.om.fanout.throttling.RateLimiter;
import com.om.fanout.transform.*;

import java.util.ArrayList;
import java.util.List;

public class App {
    public static void main(String[] args) {
        System.out.println("Starting Fanout Engine...");

        // 1. Load Configuration
        ConfigLoader configLoader = new ConfigLoader();
        AppConfig config;
        try {
            config = configLoader.load();
            System.out.println("Config Loaded: " + config);
            if (config == null)
                throw new RuntimeException("Config is null!");
            if (config.getInput() == null)
                System.err.println("Input Config is null!");
            if (config.getSinks() == null)
                System.err.println("Sinks Config is null!");
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        // 2. Initialize Services
        FileReaderService fileReaderService = new FileReaderService();
        RecordParser recordParser = new RecordParser();

        // 3. Initialize Sinks and Transformers
        List<SinkHandler> sinkHandlers = new ArrayList<>();

        // Better: iterate over config? The config structure is Map<String, SinkConfig>
        // But I need to map "rest" key to RestSink + JsonTransformer

        if (config.getSinks().containsKey("rest")) {
            AppConfig.SinkConfig sc = config.getSinks().get("rest");
            sinkHandlers.add(new SinkHandler(
                    new RestSink(sc.getUrl(), new RateLimiter(sc.getRateLimit())),
                    new JsonTransformer()));
        }
        if (config.getSinks().containsKey("grpc")) {
            AppConfig.SinkConfig sc = config.getSinks().get("grpc");
            sinkHandlers.add(new SinkHandler(
                    new GrpcSink(sc.getEndpoint(), new RateLimiter(sc.getRateLimit())),
                    new ProtobufTransformer()));
        }
        if (config.getSinks().containsKey("mq")) {
            AppConfig.SinkConfig sc = config.getSinks().get("mq");
            sinkHandlers.add(new SinkHandler(
                    new MessageQueueSink(sc.getTopic(), new RateLimiter(sc.getRateLimit())),
                    new XmlTransformer()));
        }
        if (config.getSinks().containsKey("db")) {
            AppConfig.SinkConfig sc = config.getSinks().get("db");
            sinkHandlers.add(new SinkHandler(
                    new WideColumnDbSink(sc.getConnection(), new RateLimiter(sc.getRateLimit())),
                    new AvroTransformer()));
        }

        // 4. Start Orchestrator
        // Buffer size 1000, Max concurrency 500 (Simulating limited resources)
        FanOutOrchestrator orchestrator = new FanOutOrchestrator(
                fileReaderService,
                recordParser,
                sinkHandlers,
                1000,
                500);

        orchestrator.run(config.getInput().getFilePath());

        System.out.println("Fanout Engine Finished.");
    }
}
