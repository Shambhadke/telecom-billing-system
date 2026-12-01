package com.nexustel.common.dto;

public record PaymentCompletedEvent(
        String customerId,
        String userId,
        String invoiceId,
        String invoiceNumber,
        double amount,
        String transactionId
) {
}
