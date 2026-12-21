package com.checkout.payment.gateway.model;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PostPaymentRequestTest {

  private static final int FUTURE_YEAR = YearMonth.now(ZoneOffset.UTC)
      .plusYears(2)
      .getYear();

  private static final String WHITESPACE_STRING = "        ";

  private static ValidatorFactory validatorFactory;
  private static Validator validator;

  @BeforeAll
  static void setUp() {
    validatorFactory = Validation.buildDefaultValidatorFactory();
    validator = validatorFactory.getValidator();
  }

  @AfterAll
  static void tearDown() {
    validatorFactory.close();
  }

  @ParameterizedTest
  @MethodSource("validRequests")
  void validRequests_shouldPassValidation(PostPaymentRequest request) {
    assertTrue(validator.validate(request).isEmpty());
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {
      WHITESPACE_STRING,
      "1234567890123",        // 13 digits (too short)
      "12345678901234567890", // 20 digits (too long)
      "222240534324887a",     // non-numeric
      "2222 4053 4324 8877"   // spaces
  })
  void invalidCardNumber_shouldFailValidation(String cardNumber) {
    PostPaymentRequest request = new PostPaymentRequest(
        cardNumber,
        4,
        FUTURE_YEAR,
        "GBP",
        100,
        "123"
    );

    assertHasViolationOn(request, "cardNumber");
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(ints = {0, 13, -1, Integer.MAX_VALUE})
  void invalidExpiryMonth_shouldFailValidation(Integer month) {
    PostPaymentRequest request = new PostPaymentRequest(
        "2222405343248877",
        month,
        FUTURE_YEAR,
        "GBP",
        100,
        "123"
    );

    assertHasViolationOn(request, "expiryMonth");
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(ints = {999, 10000, -5555, Integer.MAX_VALUE})
  void invalidExpiryYear_shouldFailValidation(Integer year) {
    PostPaymentRequest request = new PostPaymentRequest(
        "2222405343248877",
        4,
        year,
        "GBP",
        100,
        "123"
    );

    assertHasViolationOn(request, "expiryYear");
  }

  @Test
  void expiredCard_shouldFailValidation() {
    YearMonth lastMonth = YearMonth.now(ZoneOffset.UTC).minusMonths(1);
    PostPaymentRequest request = new PostPaymentRequest(
        "2222405343248877",
        lastMonth.getMonthValue(),
        lastMonth.getYear(),
        "GBP",
        100,
        "123"
    );

    assertHasViolationOn(request, "expiryYear");
  }

  @Test
  void currentMonthAndYearExpiry_shouldPassValidation() {
    YearMonth thisMonth = YearMonth.now(ZoneOffset.UTC);
    PostPaymentRequest request = new PostPaymentRequest(
        "2222405343248877",
        thisMonth.getMonthValue(),
        thisMonth.getYear(),
        "GBP",
        100,
        "123"
    );

    assertTrue(validator.validate(request).isEmpty());
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {WHITESPACE_STRING, "JPY", "gbp", "US", "EURO"})
  void invalidCurrency_shouldFailValidation(String currency) {
    PostPaymentRequest request = new PostPaymentRequest(
        "2222405343248877",
        4,
        FUTURE_YEAR,
        currency,
        100,
        "123"
    );

    assertHasViolationOn(request, "currency");
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(ints = {0, -100, Integer.MIN_VALUE})
  void nonPositiveAmount_shouldFailValidation(Integer amount) {
    PostPaymentRequest request = new PostPaymentRequest(
        "2222405343248877",
        4,
        FUTURE_YEAR,
        "GBP",
        amount,
        "123"
    );

    assertHasViolationOn(request, "amount");
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {WHITESPACE_STRING, "12", "12345", "12a"})
  void invalidCvv_shouldFailValidation(String cvv) {
    PostPaymentRequest request = new PostPaymentRequest(
        "2222405343248877",
        4,
        FUTURE_YEAR,
        "GBP",
        100,
        cvv
    );

    assertHasViolationOn(request, "cvv");
  }

  private void assertHasViolationOn(PostPaymentRequest request, String fieldName) {
    Set<ConstraintViolation<PostPaymentRequest>> violations = validator.validate(request);
    boolean hasViolation = violations.stream()
        .map(violation -> violation.getPropertyPath().toString())
        .anyMatch(path -> path.equals(fieldName));
    assertTrue(
        hasViolation,
        () -> "Expected violation on '" + fieldName + "', but got: " + violations
    );
  }

  private static Stream<PostPaymentRequest> validRequests() {
    return Stream.of(
        // standard 16-digit card, 3-digit CVV
        new PostPaymentRequest(
            "2222405343248877",
            4,
            FUTURE_YEAR,
            "GBP",
            100,
            "123"
        ),

        // min card length (14), min month (1), min amount (1), cvv with leading zero
        new PostPaymentRequest(
            "12345678901234",
            1,
            FUTURE_YEAR,
            "EUR",
            1,
            "023"),

        // max card length (19), max month (12), max year, 4-digit CVV
        new PostPaymentRequest(
            "1234567890123456789",
            12,
            9999,
            "USD",
            500,
            "1234")
    );
  }
}