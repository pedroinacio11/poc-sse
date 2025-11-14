package com.exemplo.proposta.sse;

import com.exemplo.proposta.dto.StatusPropostaDto;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PropostaSseService {

    private final Map<String, SseEmitter> emitters = new ConcurrentHashMap<>();

    public SseEmitter registrar(String idProposta) {
        SseEmitter emitter = new SseEmitter(15000L);
        emitters.put(idProposta, emitter);

        emitter.onCompletion(() -> emitters.remove(idProposta));
        emitter.onTimeout(() -> emitters.remove(idProposta));
        emitter.onError(e -> emitters.remove(idProposta));

        return emitter;
    }

    public void enviarStatusFinal(StatusPropostaDto status) {
        SseEmitter emitter = emitters.get(status.idProposta());
        if (emitter == null) return;

        try {
            emitter.send(SseEmitter.event().name("status").data(status));
            emitter.complete();
        } catch (IOException e) {
            emitter.completeWithError(e);
        } finally {
            emitters.remove(status.idProposta());
        }
    }
}
