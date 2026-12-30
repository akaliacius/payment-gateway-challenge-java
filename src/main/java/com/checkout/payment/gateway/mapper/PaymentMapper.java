package com.checkout.payment.gateway.mapper;

import com.checkout.payment.gateway.model.BankPaymentRequest;
import com.checkout.payment.gateway.model.PostPaymentRequest;

public final class PaymentMapper {

  private PaymentMapper() {

  }

  public static BankPaymentRequest toBankPaymentRequest(PostPaymentRequest request) {
    String formattedExpiry = String.format(
        "%02d/%d",
        request.expiryMonth(),
        request.expiryYear()
    );

    return new BankPaymentRequest(
        request.cardNumber(),
        formattedExpiry,
        request.currency(),
        request.amount(),
        request.cvv()
    );
  }
}
