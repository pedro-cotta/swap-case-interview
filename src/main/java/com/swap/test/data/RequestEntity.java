package com.swap.test.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "requests")
public class RequestEntity {
    @Id
    private String id = UUID.randomUUID().toString();
    @Column(name = "user_name")
    private String user;
    private String repository;
    private String webhookUrl;
    private String githubToken;
    private OffsetDateTime createdAt = OffsetDateTime.now();
    private OffsetDateTime dueAt;
    private String status;
    private int attempts;

    public String getId() {
        return id;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String v) {
        user = v;
    }

    public String getRepository() {
        return repository;
    }

    public void setRepository(String v) {
        repository = v;
    }

    public String getWebhookUrl() {
        return webhookUrl;
    }

    public void setWebhookUrl(String v) {
        webhookUrl = v;
    }

    public String getGithubToken() {
        return githubToken;
    }

    public void setGithubToken(String v) {
        githubToken = v;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime v) {
        createdAt = v;
    }

    public OffsetDateTime getDueAt() {
        return dueAt;
    }

    public void setDueAt(OffsetDateTime v) {
        dueAt = v;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String v) {
        status = v;
    }

    public int getAttempts() {
        return attempts;
    }

    public void setAttempts(int v) {
        attempts = v;
    }
}
