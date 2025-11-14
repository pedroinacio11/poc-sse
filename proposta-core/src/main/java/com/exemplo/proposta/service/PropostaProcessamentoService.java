package com.exemplo.proposta.service;

import com.exemplo.proposta.dto.StatusPropostaDto;
import com.exemplo.proposta.sse.PropostaSseService;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class PropostaProcessamentoService {

    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
    private final PropostaSseService sseService;
    private final Random random = new Random();

    public PropostaProcessamentoService(PropostaSseService sseService) {
        this.sseService = sseService;
    }

    public void processarAsync(String idProposta) {
        executor.execute(() -> {
            try {
                int segundos = 5;
                Thread.sleep(Duration.ofSeconds(segundos));
                boolean aprovada = random.nextBoolean();
                StatusPropostaDto status = aprovada
                        ? StatusPropostaDto.aprovada(idProposta)
                        : StatusPropostaDto.reprovada(idProposta);

                sseService.enviarStatusFinal(status);
            } catch (Exception e) {
                sseService.enviarStatusFinal(StatusPropostaDto.erro(idProposta, e.getMessage()));
            }
        });
    }
}
