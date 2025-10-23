package com.swap.test.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.swap.test.api.dto.CreateRequestDTO;
import com.swap.test.api.dto.SnapshotPayloadDTO;
import com.swap.test.core.SnapshotService;
import com.swap.test.data.RequestEntity;
import com.swap.test.data.RequestRepository;
import com.swap.test.data.SnapshotEntity;
import com.swap.test.data.SnapshotRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.Map;

@RestController
@RequestMapping("/requests")
public class RequestController {
    private final SnapshotService snapshotService;
    private final RequestRepository requestRepository;
    private final SnapshotRepository snapshotRepository;
    private final ObjectMapper om;

    public RequestController(SnapshotService snapshotService, RequestRepository requestRepository, SnapshotRepository snapshotRepository, ObjectMapper om) {
        this.snapshotService = snapshotService;
        this.requestRepository = requestRepository;
        this.snapshotRepository = snapshotRepository;
        this.om = om;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> create(@RequestBody @Valid CreateRequestDTO in) throws JsonProcessingException {
        var req = new RequestEntity();
        req.setUser(in.user());
        req.setRepository(in.repository());
        req.setWebhookUrl(in.webhookUrl());
        req.setGithubToken(in.githubToken());
        req.setStatus("PENDING");
        req.setDueAt(OffsetDateTime.now().plusDays(1));
        SnapshotPayloadDTO payload = snapshotService.capture(in.user(), in.repository(), in.githubToken());
        requestRepository.save(req);
        var snap = new SnapshotEntity();
        snap.setRequestId(req.getId());
        snap.setPayloadJson(om.writeValueAsString(payload));
        snapshotRepository.save(snap);
        return ResponseEntity.created(URI.create("/requests/" + req.getId())).body(Map.of("requestId", req.getId(), "dueAt", req.getDueAt().toString()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable String id) {
        return requestRepository.findById(id).map(r -> {
            var body = new java.util.LinkedHashMap<String, Object>();
            body.put("id", r.getId());
            body.put("user", r.getUser());
            body.put("repository", r.getRepository());
            body.put("webhookUrl", r.getWebhookUrl());
            body.put("createdAt", r.getCreatedAt().toString());
            body.put("dueAt", r.getDueAt().toString());
            body.put("status", r.getStatus());
            body.put("attempts", r.getAttempts());
            snapshotRepository.findById(id).ifPresent(s -> body.put("payloadJson", s.getPayloadJson()));
            return ResponseEntity.ok(body);
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/retry")
    @Transactional
    public ResponseEntity<?> retry(@PathVariable String id) {
        return requestRepository.findById(id).map(r -> {
            r.setStatus("PENDING");
            r.setDueAt(OffsetDateTime.now().plusMinutes(1));
            requestRepository.save(r);
            return ResponseEntity.accepted().body(java.util.Map.of("message", "requeued", "dueAt", r.getDueAt().toString()));
        }).orElse(ResponseEntity.notFound().build());
    }
}
