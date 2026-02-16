package com.om.fanout.sink;

public interface Sink {

    String getName();

    void send(Object transformedData);

    default void shutdown() {
    }
}
