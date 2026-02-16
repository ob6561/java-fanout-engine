package com.om.fanout.transform;

import com.om.fanout.model.Record;
import java.util.HashMap;
import java.util.Map;

public class AvroTransformer implements Transformer {
    @Override
    public Object transform(Record record) {
        // For Wide-Column DBs, we often pass a Map (CQL Map)
        Map<String, Object> map = new HashMap<>();
        map.put("key", record.getId());
        map.put("value", record.getPayload());
        return map;
    }
}
