package com.checkout.payment.gateway.client;

import com.checkout.payment.gateway.exception.BankClientException;
import com.checkout.payment.gateway.model.BankPaymentRequest;
import com.checkout.payment.gateway.model.BankPaymentResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import java.util.Optional;

@Component
public class BankClient {

  private static final Logger LOG = LoggerFactory.getLogger(BankClient.class);

  private final RestTemplate restTemplate;
  private final String bankSimulatorUrl;

  public BankClient(
      RestTemplate restTemplate,
      @Value("${bank.simulator.url}") String bankSimulatorUrl) {
    this.restTemplate = restTemplate;
    this.bankSimulatorUrl = bankSimulatorUrl;
  }

  public BankPaymentResponse sendPayment(BankPaymentRequest request) {
    try {
      ResponseEntity<BankPaymentResponse> response = restTemplate.postForEntity(
          bankSimulatorUrl,
          request,
          BankPaymentResponse.class
      );

      return Optional.ofNullable(response.getBody())
          .orElseThrow(() -> new BankClientException("Acquiring bank returned an empty response"));

    } catch (HttpStatusCodeException ex) {
      LOG.error("Acquiring bank returned HTTP status {}", ex.getStatusCode().value());
      throw new BankClientException(
          "Acquiring bank returned error status: " + ex.getStatusCode().value(),
          ex
      );

    } catch (RestClientException ex) {
      LOG.error("Failed to communicate with acquiring bank", ex);
      throw new BankClientException("Failed to communicate with acquiring bank", ex);
    }
  }
}
