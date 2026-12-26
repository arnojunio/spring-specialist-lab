package com.processoflow.web;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import com.processoflow.domain.Processo;
import com.processoflow.domain.Protocolo;
import com.processoflow.exceptions.ProcessoNotFoundException;
import com.processoflow.service.ProcessoService;
import com.processoflow.web.dtos.AbrirProcessoRequest;
import com.processoflow.web.dtos.DeferirProcessoRequest;
import com.processoflow.web.dtos.EncaminharProcessoRequest;
import com.processoflow.web.dtos.IndeferirProcessoRequest;
import com.processoflow.web.dtos.ProcessoResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/processos")
public class ProcessoController {

    private final ProcessoService processoService;

    public ProcessoController(ProcessoService processoService) {
        this.processoService = processoService;
    }

    @PostMapping
    public ResponseEntity<ProcessoResponse> abrirProcesso(@RequestBody @Valid AbrirProcessoRequest request,
            UriComponentsBuilder uriBuilder) {

        this.processoService.abrir(request.numProtocolo(), request.assunto());
        Optional<Processo> processo = this.processoService.buscarPorProtocolo(new Protocolo(request.numProtocolo()));
        Processo processoSalvo = processo.orElseThrow(() -> new ProcessoNotFoundException(request.numProtocolo()));

        var response = ProcessoResponse.from(processoSalvo);

        var location = uriBuilder.path("/api/processos/{protocolo}")
                .buildAndExpand(processoSalvo.getProtocolo().numero())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{protocolo}")
    public ResponseEntity<ProcessoResponse> buscarPorProtocolo(@PathVariable String protocolo) {
        var response = this.buscarProcessoResponse(protocolo);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{protocolo}/encaminhamentos")
    public ResponseEntity<ProcessoResponse> encaminhar(@PathVariable String protocolo,
            @RequestBody @Valid EncaminharProcessoRequest request) {
        this.processoService.encaminhar(protocolo, request.setorDestino(), request.analista(), request.despacho());
        var response = this.buscarProcessoResponse(protocolo);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{protocolo}/deferimento")
    public ResponseEntity<ProcessoResponse> deferir(@PathVariable String protocolo,
            @RequestBody @Valid DeferirProcessoRequest request) {
        this.processoService.deferir(protocolo, request.parecer());

        var response = this.buscarProcessoResponse(protocolo);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{protocolo}/indeferimento")
    public ResponseEntity<ProcessoResponse> indeferir(@PathVariable String protocolo,
            @RequestBody @Valid IndeferirProcessoRequest request) {
        this.processoService.indeferir(protocolo, request.motivo());

        var response = this.buscarProcessoResponse(protocolo);

        return ResponseEntity.ok(response);
    }

    private ProcessoResponse buscarProcessoResponse(String protocolo) {
        Optional<Processo> processo = this.processoService.buscarPorProtocolo(new Protocolo(protocolo));
        return processo.map(ProcessoResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Protocolo não encontrado!"));
    }

}
