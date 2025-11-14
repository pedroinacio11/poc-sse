package com.exemplo.negociacao.client;

import com.exemplo.negociacao.dto.StatusPropostaDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;

@Component
public class PropostaCoreSseClient {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;

    public PropostaCoreSseClient(
            @Value("${proposta-core.base-url}") String baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newBuilder().build();
        this.objectMapper = new ObjectMapper();
    }

    public StatusPropostaDto aguardarStatusFinal(String idProposta) throws Exception {
        URI uri = URI.create(baseUrl + "/propostas/" + idProposta + "/event-stream");

        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .GET()
                .header("Accept", "text/event-stream")
                .build();

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IllegalStateException("Falha no SSE: HTTP " + response.statusCode());
        }

        String body = response.body();
        String dataLine = Arrays.stream(body.split("\\R"))
                .filter(l -> l.startsWith("data:"))
                .reduce((first, second) -> second)
                .orElseThrow(() -> new IllegalStateException("Nenhuma linha data: no SSE"));

        String json = dataLine.substring("data:".length()).trim();
        return objectMapper.readValue(json, StatusPropostaDto.class);
    }
}
