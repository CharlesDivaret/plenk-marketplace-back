package com.marketplace.pleenk_marketplace.service;

import com.marketplace.pleenk_marketplace.dto.PleenkWebhookPayload;
import com.marketplace.pleenk_marketplace.model.Order;
import com.marketplace.pleenk_marketplace.model.OrderStatus;
import com.marketplace.pleenk_marketplace.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebhookService {

    private final OrderRepository orderRepository;

    private static final String PLEENK_PUBLIC_KEY = """
            -----BEGIN PUBLIC KEY-----
            MIGbMBAGByqGSM49AgEGBSuBBAAjA4GGAAQA8vcy72W3PbALsobv+ihXAbBHhzxV
            Gf6nb+Q+KR2ysuSC3SVtNsMrE+mkdVUPhhW84ZSXq2vzoA0FCTw7Faz6SnoAMb0D
            izd47yANu1E0zYja8+FX0d1TGsvqTXNQamZbqTAMi0xM29BHqomuZZ8L1eJzh/Z6
            IroWGTPLdk8s1uO4pnE=
            -----END PUBLIC KEY-----
            """;

    public boolean verifySignature(String signatureHeader, String rawBody) {
        try {
            String publicKeyPEM = PLEENK_PUBLIC_KEY
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");

            byte[] encodedPublicKey = Base64.getDecoder().decode(publicKeyPEM);
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(encodedPublicKey);
            KeyFactory keyFactory = KeyFactory.getInstance("EC");
            PublicKey publicKey = keyFactory.generatePublic(keySpec);

            byte[] signatureBytes = Base64.getUrlDecoder().decode(signatureHeader);

            Signature sig = Signature.getInstance("SHA512withECDSA");
            sig.initVerify(publicKey);
            sig.update(rawBody.getBytes(StandardCharsets.UTF_8));

            boolean isValid = sig.verify(signatureBytes);

            if (isValid) {
                log.info("Webhook signature is VALID");
            } else {
                log.warn("Webhook signature is INVALID");
            }

            return isValid;

        } catch (Exception e) {
            log.error("Error verifying webhook signature", e);
            return false;
        }
    }

    @Transactional
    public void handlePaymentWebhook(PleenkWebhookPayload payload) {
        log.info("Processing webhook for payment: {}", payload.getData().getPaymentId());

        String transactionRef = payload.getData().getTransactionRef();
        String orderId = transactionRef.replace("ORDER-", "");

        Order order = orderRepository.findById(Long.parseLong(orderId))
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        order.setPleenkPaymentId(payload.getData().getPaymentId());

        String webhookStatus = payload.getData().getStatus();

        switch (webhookStatus) {
            case "CONFIRMED" -> {
                order.setStatus(OrderStatus.PAID);
                order.setPaidAt(LocalDateTime.now());
            }
            case "FAILED", "CANCELLED" -> {
                order.setStatus(OrderStatus.FAILED);
            }
            default -> {
                log.warn("Unknown webhook status: {}", webhookStatus);
            }
        }

        orderRepository.save(order);
        log.info("Order {} updated successfully", order.getId());
    }
}
