package com.checkout.payment.gateway.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServiceUnavailable;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.checkout.payment.gateway.exception.BankClientException;
import com.checkout.payment.gateway.model.BankPaymentRequest;
import com.checkout.payment.gateway.model.BankPaymentResponse;
import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

class BankClientTest {

  private static final String BANK_URL = "http://localhost:8080/payments";

  private MockRestServiceServer mockServer;
  private BankClient bankClient;

  @BeforeEach
  void setUp() {
    RestTemplate restTemplate = new RestTemplate();
    mockServer = MockRestServiceServer.createServer(restTemplate);
    bankClient = new BankClient(restTemplate, BANK_URL);
  }

  @Test
  void sendPayment_authorizedResponse() {
    mockServer.expect(requestTo(BANK_URL))
        .andExpect(method(HttpMethod.POST))
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.card_number").value("2222405343248877"))
        .andExpect(jsonPath("$.expiry_date").value("04/2028"))
        .andExpect(jsonPath("$.currency").value("GBP"))
        .andExpect(jsonPath("$.amount").value(100))
        .andExpect(jsonPath("$.cvv").value("012"))
        .andRespond(withSuccess(
            "{\"authorized\":true,\"authorization_code\":\"0bb07405-6d44-4b50-a14f-7ae0beff13ad\"}",
            MediaType.APPLICATION_JSON));

    BankPaymentResponse response = bankClient.sendPayment(sampleRequest());

    mockServer.verify();
    assertTrue(response.authorized());
    assertEquals("0bb07405-6d44-4b50-a14f-7ae0beff13ad", response.authorizationCode());
  }

  @Test
  void sendPayment_declinedResponse() {
    mockServer.expect(requestTo(BANK_URL))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withSuccess(
            "{\"authorized\":false,\"authorization_code\":\"\"}",
            MediaType.APPLICATION_JSON));

    BankPaymentResponse response = bankClient.sendPayment(sampleRequest());

    mockServer.verify();
    assertFalse(response.authorized());
    assertEquals("", response.authorizationCode());
  }

  @Test
  void sendPayment_throwsOnServiceUnavailable() {
    mockServer.expect(requestTo(BANK_URL))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withServiceUnavailable());

    assertThrows(BankClientException.class, () -> bankClient.sendPayment(sampleRequest()));
    mockServer.verify();
  }

  @Test
  void sendPayment_throwsOnBadRequest() {
    mockServer.expect(requestTo(BANK_URL))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withBadRequest());

    assertThrows(BankClientException.class, () -> bankClient.sendPayment(sampleRequest()));
    mockServer.verify();
  }

  @Test
  void sendPayment_throwsOnEmptyResponseBody() {
    mockServer.expect(requestTo(BANK_URL))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

    assertThrows(BankClientException.class, () -> bankClient.sendPayment(sampleRequest()));
    mockServer.verify();
  }

  @Test
  void sendPayment_throwsOnNetworkError() {
    mockServer.expect(requestTo(BANK_URL))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withException(new IOException("Connection refused")));

    BankClientException ex =
        assertThrows(BankClientException.class, () -> bankClient.sendPayment(sampleRequest()));
    assertEquals("Failed to communicate with acquiring bank", ex.getMessage());
    mockServer.verify();
  }

  private BankPaymentRequest sampleRequest() {
    return new BankPaymentRequest(
        "2222405343248877",
        "04/2028",
        "GBP",
        100,
        "012"
    );
  }
}
