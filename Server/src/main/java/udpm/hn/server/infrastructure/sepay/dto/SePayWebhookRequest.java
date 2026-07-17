package udpm.hn.server.infrastructure.sepay.dto;

import lombok.Data;

@Data
public class SePayWebhookRequest {
    private String id;
    private String gateway;
    private String transactionDate;
    private String accountNumber;
    private String subAccount;
    private String code;
    private String content;
    private String transferType;
    private Long transferAmount;
    private Long accumulated;
    private String referenceCode;
    private String description;
}
