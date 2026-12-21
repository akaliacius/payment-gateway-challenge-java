package com.checkout.payment.gateway.model;

import com.checkout.payment.gateway.validator.ValidCurrency;
import com.checkout.payment.gateway.validator.ValidExpiryDate;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

@ValidExpiryDate
public record PostPaymentRequest(

  @JsonProperty("card_number")
  @NotBlank(message = "Card number is required")
  @Pattern(regexp = "^[0-9]{14,19}$", message = "Card number must be 14 to 19 digits")
  String cardNumber,

  @JsonProperty("expiry_month")
  @NotNull(message = "Expiry month is required")
  @Min(value = 1, message = "Expiry month must be between 1 and 12")
  @Max(value = 12, message = "Expiry month must be between 1 and 12")
  Integer expiryMonth,

  @JsonProperty("expiry_year")
  @NotNull(message = "Expiry year is required")
  @Min(value = 1000, message = "Expiry year must be a 4-digit year")
  @Max(value = 9999, message = "Expiry year must be a 4-digit year")
  Integer expiryYear,

  @NotBlank(message = "Currency is required")
  @ValidCurrency(message = "Currency must be one of GBP, USD, or EUR")
  String currency,

  @NotNull(message = "Amount is required")
  @Positive(message = "Amount must be greater than 0")
  Integer amount,

  @NotBlank(message = "CVV is required")
  @Pattern(regexp = "^[0-9]{3,4}$", message = "CVV must be 3 or 4 digits")
  String cvv
) {

  @Override
  public String toString() {
    return "PostPaymentRequest{" +
        "card_number=" + cardNumber + // TODO: mask this
        ", expiry_month=" + expiryMonth +
        ", expiry_year=" + expiryYear +
        ", currency='" + currency + '\'' +
        ", amount=" + amount +
        ", cvv=" + "***" +
        '}';
  }
}
