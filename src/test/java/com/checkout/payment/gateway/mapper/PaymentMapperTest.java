package com.checkout.payment.gateway.mapper;

import com.checkout.payment.gateway.model.BankPaymentRequest;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import org.junit.jupiter.api.Test;

import static com.checkout.payment.gateway.mapper.PaymentMapper.toBankPaymentRequest;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class PaymentMapperTest {
  @Test
  void toBankPaymentRequest_zeroPadsSingleDigitMonth() {
    PostPaymentRequest postRequest = new PostPaymentRequest(
        "2222405343248877",
        4,
        2028,
        "GBP",
        100,
        "012"
    );

    BankPaymentRequest bankRequest = toBankPaymentRequest(postRequest);

    assertEquals("2222405343248877", bankRequest.cardNumber());
    assertEquals("04/2028", bankRequest.expiryDate());
    assertEquals("GBP", bankRequest.currency());
    assertEquals(100, bankRequest.amount());
    assertEquals("012", bankRequest.cvv());
  }

  @Test
  void toBankPaymentRequest_keepsTwoDigitMonthUnchanged() {
    PostPaymentRequest postRequest = new PostPaymentRequest(
        "2222405343248877",
        12,
        2028,
        "USD",
        500,
        "1234"
    );

    BankPaymentRequest bankRequest = toBankPaymentRequest(postRequest);

    assertEquals("12/2028", bankRequest.expiryDate());
  }
}
