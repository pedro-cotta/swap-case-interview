package com.swap.test.core;

import com.swap.test.data.DeliveryEntity;
import com.swap.test.data.DeliveryRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class WebhookDispatchService {
    private final DeliveryRepository deliveries;
    private final String hmacSecret;

    public WebhookDispatchService(DeliveryRepository deliveries, @Value("${app.hmac.secret:}") String hmacSecret) {
        this.deliveries = deliveries;
        this.hmacSecret = hmacSecret;
    }

    public int postJson(String url, String json, String requestId, int attempt) {
        int status = 0;
        try {
            var sig = HmacSigner.hmacSha256Hex(hmacSecret, json);
            var client = RestClient.builder().build();
            var resp = client.post().uri(url).contentType(MediaType.APPLICATION_JSON).header("X-Signature", sig).body(json).retrieve().toBodilessEntity();
            if (resp != null && resp.getStatusCode() != null) status = resp.getStatusCode().value();
        } catch (Exception e) {
            var d = new DeliveryEntity();
            d.setRequestId(requestId);
            d.setAttempt(attempt);
            d.setHttpStatus(0);
            d.setError(e.getMessage());
            deliveries.save(d);
            return 0;
        }
        var d = new DeliveryEntity();
        d.setRequestId(requestId);
        d.setAttempt(attempt);
        d.setHttpStatus(status);
        deliveries.save(d);
        return status;
    }
}
