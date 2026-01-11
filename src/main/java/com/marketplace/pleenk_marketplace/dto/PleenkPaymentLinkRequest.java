package com.marketplace.pleenk_marketplace.dto;

import lombok.Builder;
import lombok.Data;


@Data
@Builder
public class PleenkPaymentLinkRequest {

    private String pwConfidentialityWallet;

    private String pwDescription;

    private String pwTransactionRef;

    private String pwBeneficiary0;

    private String pwCallback;

    private String pwErrorCallback;

    private String pwNotification;

    private String pwMetadata;
}
