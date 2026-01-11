package com.marketplace.pleenk_marketplace.service;

import com.marketplace.pleenk_marketplace.dto.PleenkPaymentLinkRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
@Slf4j
public class SignatureService {

    @Value("${pleenk.api.private-key}")
    private String privateKeyPEM;

    public String generateSignature(PleenkPaymentLinkRequest request) {
        try {
            Map<String, String> params = new TreeMap<>();

            if (request.getPwConfidentialityWallet() != null) {
                params.put("pw_confidentiality_wallet", request.getPwConfidentialityWallet());
            }
            if (request.getPwDescription() != null) {
                params.put("pw_description", request.getPwDescription());
            }
            if (request.getPwTransactionRef() != null) {
                params.put("pw_transaction_ref", request.getPwTransactionRef());
            }
            if (request.getPwBeneficiary0() != null) {
                params.put("pw_beneficiary_0", request.getPwBeneficiary0());
            }
            if (request.getPwCallback() != null) {
                params.put("pw_callback", request.getPwCallback());
            }
            if (request.getPwErrorCallback() != null) {
                params.put("pw_error_callback", request.getPwErrorCallback());
            }
            if (request.getPwNotification() != null) {
                params.put("pw_notification", request.getPwNotification());
            }
            if (request.getPwMetadata() != null) {
                params.put("pw_metadata", request.getPwMetadata());
            }

            String data = String.join("+", params.values());


            PrivateKey privateKey = loadPrivateKey(privateKeyPEM);

            Signature signature = Signature.getInstance("SHA512withECDSA");
            signature.initSign(privateKey);
            signature.update(data.getBytes(StandardCharsets.UTF_8));
            byte[] signatureBytes = signature.sign();

            String encodedSignature = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(signatureBytes);

            log.info("Signature generated successfully");
            return encodedSignature;

        } catch (Exception e) {
            log.error("Error generating signature", e);
            throw new RuntimeException("Failed to generate signature", e);
        }
    }


    private PrivateKey loadPrivateKey(String privateKeyPEM) throws Exception {
        String privateKeyContent = privateKeyPEM
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");

        byte[] keyBytes = Base64.getDecoder().decode(privateKeyContent);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("EC");
        return keyFactory.generatePrivate(spec);
    }
}