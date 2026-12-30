package com.checkout.payment.gateway.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class BankPaymentRequestTest {

  @Test
  void from_zeroPadsSingleDigitMonth() {
    PostPaymentRequest postRequest = new PostPaymentRequest(
        "2222405343248877", 4, 2028, "GBP", 100, "012");

    BankPaymentRequest bankRequest = BankPaymentRequest.from(postRequest);

    assertEquals("2222405343248877", bankRequest.cardNumber());
    assertEquals("04/2028", bankRequest.expiryDate());
    assertEquals("GBP", bankRequest.currency());
    assertEquals(100, bankRequest.amount());
    assertEquals("012", bankRequest.cvv());
  }

  @Test
  void from_keepsTwoDigitMonthUnchanged() {
    PostPaymentRequest postRequest = new PostPaymentRequest(
        "2222405343248877", 12, 2028, "USD", 500, "1234");

    BankPaymentRequest bankRequest = BankPaymentRequest.from(postRequest);

    assertEquals("12/2028", bankRequest.expiryDate());
  }

  @Test
  void toString_doesNotExposeCardNumberOrCvv() {
    BankPaymentRequest bankRequest = new BankPaymentRequest(
        "2222405343248877", "04/2028", "GBP", 100, "987");

    String str = bankRequest.toString();

    assertFalse(str.contains("2222405343248877"));
    assertFalse(str.contains("987"));
  }
}
