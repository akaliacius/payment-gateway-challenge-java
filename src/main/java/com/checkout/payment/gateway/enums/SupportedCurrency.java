package com.checkout.payment.gateway.enums;

import java.util.Arrays;

public enum SupportedCurrency {
  GBP, USD, EUR;

  public static boolean isSupported(String value) {
    if (value == null) {
      return false;
    }
    return Arrays.stream(values())
        .anyMatch(currency -> currency.name().equals(value));
  }
}
