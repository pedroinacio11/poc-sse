package com.exemplo.proposta.dto;

public record StatusPropostaDto(
        String idProposta,
        String status,
        String mensagem
) {
    public boolean isTerminal() {
        return "APROVADA".equalsIgnoreCase(status)
            || "REPROVADA".equalsIgnoreCase(status)
            || "ERRO".equalsIgnoreCase(status);
    }

    public static StatusPropostaDto aprovada(String id) {
        return new StatusPropostaDto(id, "APROVADA", "Proposta aprovada com sucesso");
    }

    public static StatusPropostaDto reprovada(String id) {
        return new StatusPropostaDto(id, "REPROVADA", "Proposta reprovada");
    }

    public static StatusPropostaDto erro(String id, String msg) {
        return new StatusPropostaDto(id, "ERRO", msg);
    }
}
