package com.checkout.payment.gateway.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.api.Test;

class BankPaymentRequestTest {

  @Test
  void toString_doesNotExposeCardNumberOrCvv() {
    BankPaymentRequest bankRequest = new BankPaymentRequest(
        "2222405343248877", "04/2028", "GBP", 100, "987");

    String str = bankRequest.toString();

    assertFalse(str.contains("2222405343248877"));
    assertFalse(str.contains("987"));
  }
}
