package com.checkout.payment.gateway.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record BankPaymentRequest(
    @JsonProperty("card_number")
    String cardNumber,
    @JsonProperty("expiry_date")
    String expiryDate,
    String currency,
    int amount,
    String cvv) {

  public static BankPaymentRequest from(PostPaymentRequest request) {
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

  @Override
  public String toString() {
    return "BankPaymentRequest{" +
        "expiryDate='" + expiryDate + '\'' +
        ", currency='" + currency + '\'' +
        ", amount=" + amount +
        '}';
  }
}
