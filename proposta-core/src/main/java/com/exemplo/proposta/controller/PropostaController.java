package com.exemplo.proposta.controller;

import com.exemplo.proposta.sse.PropostaSseService;
import com.exemplo.proposta.service.PropostaProcessamentoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/propostas")
public class PropostaController {

    private final PropostaProcessamentoService processamentoService;
    private final PropostaSseService sseService;

    public PropostaController(PropostaProcessamentoService processamentoService,
                              PropostaSseService sseService) {
        this.processamentoService = processamentoService;
        this.sseService = sseService;
    }

    @PostMapping("/{id}/efetivar")
    public ResponseEntity<Void> efetivar(@PathVariable String id) {
        processamentoService.processarAsync(id);
        return ResponseEntity.accepted().build();
    }

    @GetMapping(value = "/{id}/event-stream", produces = "text/event-stream")
    public SseEmitter stream(@PathVariable String id) {
        return sseService.registrar(id);
    }
}
