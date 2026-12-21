package com.checkout.payment.gateway.validator;

import com.checkout.payment.gateway.model.PostPaymentRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.YearMonth;
import java.time.ZoneOffset;

public class ExpiryDateValidator implements ConstraintValidator<ValidExpiryDate, PostPaymentRequest> {

  @Override
  public boolean isValid(PostPaymentRequest request, ConstraintValidatorContext context) {
    if (request == null || request.expiryMonth() == null || request.expiryYear() == null) {
      return true;
    }

    int month = request.expiryMonth();
    int year = request.expiryYear();

    // Let field-level @Min/@Max handle out-of-range values
    if (month < 1 || month > 12 || year < 1000 || year > 9999) {
      return true;
    }

    YearMonth expiry = YearMonth.of(year, month);
    YearMonth current = YearMonth.now(ZoneOffset.UTC);

    if (expiry.isBefore(current)) {
      context.disableDefaultConstraintViolation();
      context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
          .addPropertyNode("expiryYear")
          .addConstraintViolation();
      return false;
    }

    return true;
  }
}
