package com.swap.test.scheduler;

import com.swap.test.core.WebhookDispatchService;
import com.swap.test.data.RequestEntity;
import com.swap.test.data.RequestRepository;
import com.swap.test.data.SnapshotRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
@EnableScheduling
public class DueDispatcher {
    private final RequestRepository requests;
    private final SnapshotRepository snapshots;
    private final WebhookDispatchService dispatcher;
    private final int maxAttempts;
    private final int deadLetterDelayMinutes;

    public DueDispatcher(RequestRepository requests, SnapshotRepository snapshots, WebhookDispatchService dispatcher, @Value("${app.scheduler.max-attempts:3}") int maxAttempts, @Value("${app.scheduler.dead-letter-delay-minutes:15}") int deadLetterDelayMinutes) {
        this.requests = requests;
        this.snapshots = snapshots;
        this.dispatcher = dispatcher;
        this.maxAttempts = maxAttempts;
        this.deadLetterDelayMinutes = deadLetterDelayMinutes;
    }

    @Scheduled(fixedDelayString = "${app.scheduler.dispatch-interval:60000}")
    public void run() {
        var now = OffsetDateTime.now().plusHours(24); //Apenas teste para ver executando, visto que o requisito pede que seja enviado em D+1
        for (RequestEntity r : requests.findTop50ByStatusAndDueAtBeforeOrderByDueAtAsc("PENDING", now)) {
            snapshots.findById(r.getId()).ifPresent(snap -> {
                int attempt = r.getAttempts() + 1;
                int status = dispatcher.postJson(r.getWebhookUrl(), snap.getPayloadJson(), r.getId(), attempt);
                if (status >= 200 && status < 300) {
                    r.setStatus("SENT");
                } else {
                    r.setAttempts(attempt);
                    if (attempt < maxAttempts) {
                        r.setDueAt(OffsetDateTime.now().plusMinutes(deadLetterDelayMinutes));
                    } else {
                        r.setStatus("DEAD_LETTER");
                    }
                }
                requests.save(r);
            });
        }
    }
}
