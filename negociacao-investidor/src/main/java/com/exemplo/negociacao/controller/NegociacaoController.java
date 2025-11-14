package com.exemplo.negociacao.controller;

import com.exemplo.negociacao.client.PropostaCoreRestClient;
import com.exemplo.negociacao.client.PropostaCoreSseClient;
import com.exemplo.negociacao.dto.EmProcessamentoDto;
import com.exemplo.negociacao.dto.StatusPropostaDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.*;

@RestController
@RequestMapping("/negociacao")
public class NegociacaoController {

    private final PropostaCoreRestClient restClient;
    private final PropostaCoreSseClient sseClient;

    private final ExecutorService executor =
            Executors.newVirtualThreadPerTaskExecutor();

    public NegociacaoController(PropostaCoreRestClient restClient,
                                PropostaCoreSseClient sseClient) {
        this.restClient = restClient;
        this.sseClient = sseClient;
    }

    @PostMapping("/propostas/{id}/efetivar")
    public ResponseEntity<?> efetivar(@PathVariable String id) {

        restClient.efetivar(id);

        Future<StatusPropostaDto> future = executor.submit(() -> sseClient.aguardarStatusFinal(id));

        try {
            StatusPropostaDto status = future.get(7, TimeUnit.SECONDS);
            return ResponseEntity.ok(status);

        } catch (TimeoutException e) {
            future.cancel(true);
            EmProcessamentoDto body = new EmProcessamentoDto(id, "PROCESSANDO");
            return ResponseEntity.accepted().body(body);

        } catch (Exception e) {
            future.cancel(true);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "erro", "Falha ao efetivar proposta",
                            "detalhe", e.getMessage()
                    ));
        }
    }
}
