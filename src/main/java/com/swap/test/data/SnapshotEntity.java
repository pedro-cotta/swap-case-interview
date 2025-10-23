package com.swap.test.data;

import jakarta.persistence.*;

@Entity
@Table(name = "snapshots")
public class SnapshotEntity {
    @Id
    private String requestId;
    @Lob
    @Column(columnDefinition = "CLOB")
    private String payloadJson;

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String v) {
        requestId = v;
    }

    public String getPayloadJson() {
        return payloadJson;
    }

    public void setPayloadJson(String v) {
        payloadJson = v;
    }
}
