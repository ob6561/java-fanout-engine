package com.om.fanout.transform;

import com.om.fanout.model.Record;
import java.util.Map;

public class XmlTransformer implements Transformer {
    @Override
    public Object transform(Record record) {
        StringBuilder xml = new StringBuilder();
        xml.append("<record>");
        xml.append("<id>").append(record.getId()).append("</id>");
        xml.append("<payload>");
        if (record.getPayload() != null) {
            for (Map.Entry<String, Object> entry : record.getPayload().entrySet()) {
                xml.append("<").append(entry.getKey()).append(">")
                        .append(entry.getValue())
                        .append("</").append(entry.getKey()).append(">");
            }
        }
        xml.append("</payload>");
        xml.append("</record>");
        return xml.toString();
    }
}
