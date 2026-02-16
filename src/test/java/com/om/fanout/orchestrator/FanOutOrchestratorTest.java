
package com.om.fanout.orchestrator;

import com.om.fanout.ingestion.FileReaderService;
import com.om.fanout.ingestion.RecordParser;
import com.om.fanout.model.Record;
import com.om.fanout.sink.Sink;
import com.om.fanout.transform.Transformer;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class FanOutOrchestratorTest {

    @Test
    void testRunCallSinks() {
        // Stubs
        FileReaderService fileReaderService = new FileReaderService() {
            @Override
            public Stream<String> read(String filePath) {
                return Stream.of("line1");
            }
        };

        RecordParser recordParser = new RecordParser() {
            @Override
            public Record parse(String line) {
                return new Record("1", Map.of("k", "v"));
            }
        };

        AtomicBoolean sinkCalled = new AtomicBoolean(false);
        Sink sink = new Sink() {
            @Override
            public String getName() {
                return "TestSink";
            }

            @Override
            public void send(Object transformedData) {
                if ("transformed".equals(transformedData)) {
                    sinkCalled.set(true);
                }
            }

            @Override
            public void shutdown() {
            }
        };

        Transformer transformer = record -> "transformed";

        FanOutOrchestrator.SinkHandler handler = new FanOutOrchestrator.SinkHandler(sink, transformer);
        FanOutOrchestrator orchestrator = new FanOutOrchestrator(
                fileReaderService,
                recordParser,
                List.of(handler),
                10,
                5);

        // Run
        orchestrator.run("test.jsonl");

        // Verify
        assertTrue(sinkCalled.get(), "Sink should have been called with 'transformed'");
    }
}
