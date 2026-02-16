package com.om.fanout.transform;

import com.om.fanout.model.Record;

public interface Transformer {
    Object transform(Record record);
}
