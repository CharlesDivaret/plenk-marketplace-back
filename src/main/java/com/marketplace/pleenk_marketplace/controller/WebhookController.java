package com.marketplace.pleenk_marketplace.controller;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marketplace.pleenk_marketplace.dto.PleenkWebhookPayload;
import com.marketplace.pleenk_marketplace.service.WebhookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
@Slf4j
public class WebhookController {

    private final WebhookService webhookService;

    @PostMapping("/pleenk")
    public ResponseEntity<Void> handlePleenkWebhook(
            @RequestHeader(value = "pleenk-signature", required = false) String signature,
            @RequestBody String rawBody) {

        if (signature == null || signature.isEmpty()) {
            log.warn("No signature provided in webhook");
            return ResponseEntity.badRequest().build();
        }

        boolean isValid = webhookService.verifySignature(signature, rawBody);
        if (!isValid) {
            log.error("Invalid webhook signature");
            return ResponseEntity.status(401).build();
        }

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(rawBody);
            JsonNode events = root.get("events");

            if (events != null && events.isArray() && events.size() > 0) {
                JsonNode firstEvent = events.get(0);
                String eventType = firstEvent.get("eventType").asText();

                if ("PAYMENT".equals(eventType)) {
                    PleenkWebhookPayload payload = new PleenkWebhookPayload();
                    payload.setType(eventType);

                    PleenkWebhookPayload.PaymentData paymentData = new PleenkWebhookPayload.PaymentData();
                    JsonNode data = firstEvent.get("data");

                    paymentData.setTransactionRef(data.get("transactionRef").asText());
                    paymentData.setPaymentId(data.get("paymentId").asText());
                    paymentData.setStatus(data.get("status").asText());

                    if (data.has("metadata")) {
                        paymentData.setMetadata(data.get("metadata").asText());
                    }

                    payload.setData(paymentData);

                    webhookService.handlePaymentWebhook(payload);

                    log.info("Webhook processed successfully");
                    return ResponseEntity.ok().build();
                } else {
                    log.warn("Unsupported event type: {}", eventType);
                    return ResponseEntity.ok().build();
                }
            } else {
                log.warn("No events found in webhook payload");
                return ResponseEntity.badRequest().build();
            }

        } catch (Exception e) {
            log.error("Error processing webhook", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
