package com.marketplace.pleenk_marketplace.dto;

import lombok.Data;

@Data
public class PleenkWebhookPayload {

    private String type;

    private PaymentData data;

    @Data
    public static class PaymentData {
        private String transactionRef;
        private String paymentId;
        private String metadata;
        private String status;
    }
}
