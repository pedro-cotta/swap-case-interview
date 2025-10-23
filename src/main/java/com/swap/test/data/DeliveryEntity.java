package com.swap.test.data;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "deliveries")
public class DeliveryEntity {
    @Id
    @GeneratedValue
    private Long id;
    private String requestId;
    private int attempt;
    private OffsetDateTime attemptedAt = OffsetDateTime.now();
    private int httpStatus;
    @Lob
    private String error;

    public Long getId() {
        return id;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String v) {
        requestId = v;
    }

    public int getAttempt() {
        return attempt;
    }

    public void setAttempt(int v) {
        attempt = v;
    }

    public OffsetDateTime getAttemptedAt() {
        return attemptedAt;
    }

    public void setAttemptedAt(OffsetDateTime v) {
        attemptedAt = v;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public void setHttpStatus(int v) {
        httpStatus = v;
    }

    public String getError() {
        return error;
    }

    public void setError(String v) {
        error = v;
    }
}
