package com.marketplace.pleenk_marketplace.service;


import com.marketplace.pleenk_marketplace.dto.PaymentRequest;
import com.marketplace.pleenk_marketplace.dto.PaymentResponse;
import com.marketplace.pleenk_marketplace.dto.PleenkPaymentLinkRequest;
import com.marketplace.pleenk_marketplace.model.Order;
import com.marketplace.pleenk_marketplace.model.OrderStatus;
import com.marketplace.pleenk_marketplace.model.Product;
import com.marketplace.pleenk_marketplace.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final ProductService productService;
    private final OrderRepository orderRepository;
    private final SignatureService signatureService;

    @Value("${pleenk.api.confidentiality-wallet}")
    private String confidentialityWallet;

    @Value("${server.base-url:http://localhost:8080}")
    private String baseUrl;

    @Value("${frontend.base-url:http://localhost:3000}")
    private String frontendUrl;

    @Transactional
    public PaymentResponse createPayment(PaymentRequest request) {
        Product product = productService.getProductById(request.getProductId());

        BigDecimal amount = product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));

        Order order = new Order();
        order.setProduct(product);
        order.setAmount(amount);
        order.setStatus(OrderStatus.PENDING);
        order = orderRepository.save(order);

        String transactionRef = "ORDER-" + order.getId();
        String beneficiary = confidentialityWallet + "|" + amount.toPlainString();

        PleenkPaymentLinkRequest pleenkRequest = PleenkPaymentLinkRequest.builder()
                .pwConfidentialityWallet(confidentialityWallet)
                .pwDescription("Payment for " + product.getName())
                .pwTransactionRef(transactionRef)
                .pwBeneficiary0(beneficiary)
                .pwCallback(frontendUrl + "/success?orderId=" + order.getId())
                .pwErrorCallback(frontendUrl + "/error?orderId=" + order.getId())
                .pwNotification(baseUrl + "/api/webhooks/pleenk")
                .build();

        String signature = signatureService.generateSignature(pleenkRequest);

        String paymentUrl = buildPleenkPaymentUrl(pleenkRequest, signature);

        order.setPleenkPaymentUrl(paymentUrl);
        orderRepository.save(order);

        log.info("Payment link created for order {}: {}", order.getId(), paymentUrl);

        return new PaymentResponse(
                order.getId(),
                paymentUrl,
                order.getStatus().name()
        );
    }

    private String buildPleenkPaymentUrl(PleenkPaymentLinkRequest request, String signature) {
        return UriComponentsBuilder.fromUriString("https://app.sandbox.pleenk.com/payment")
                .queryParam("pw_confidentiality_wallet", request.getPwConfidentialityWallet())
                .queryParam("pw_description", request.getPwDescription())
                .queryParam("pw_transaction_ref", request.getPwTransactionRef())
                .queryParam("pw_beneficiary_0", request.getPwBeneficiary0())
                .queryParam("pw_callback", request.getPwCallback())
                .queryParam("pw_error_callback", request.getPwErrorCallback())
                .queryParam("pw_notification", request.getPwNotification())
                .queryParam("signature", signature)
                .toUriString();
    }

    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
    }
}
