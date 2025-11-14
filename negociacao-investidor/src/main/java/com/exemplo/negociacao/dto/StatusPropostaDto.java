package com.exemplo.negociacao.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StatusPropostaDto(
        String idProposta,
        String status,
        String mensagem
) {}
