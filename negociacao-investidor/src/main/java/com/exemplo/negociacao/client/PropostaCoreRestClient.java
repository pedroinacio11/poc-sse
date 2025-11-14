package com.exemplo.negociacao.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PropostaCoreRestClient {

    private final RestClient restClient;

    public PropostaCoreRestClient(@Value("${proposta-core.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public void efetivar(String idProposta) {
        ResponseEntity<Void> response = restClient.post()
                .uri("/propostas/{id}/efetivar", idProposta)
                .retrieve()
                .toBodilessEntity();

        if (response.getStatusCode().value() != 202
                && !response.getStatusCode().is2xxSuccessful()) {
            throw new IllegalStateException("Falha ao chamar proposta-core: " + response.getStatusCode());
        }
    }
}
