package com.om.fanout.transform;

import com.om.fanout.model.Record;
import java.nio.charset.StandardCharsets;

public class ProtobufTransformer implements Transformer {
    @Override
    public Object transform(Record record) {
        // Simulating Protobuf serialization by converting to a compact string bytes
        // In a real app, this would use generated Protobuf classes
        return ("proto:" + record.getId() + ":" + record.getPayload()).getBytes(StandardCharsets.UTF_8);
    }
}
