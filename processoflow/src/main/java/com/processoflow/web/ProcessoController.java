package com.processoflow.web;

import java.util.Optional;

import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/processos")
@Tag(name = "Processo Flow", description = "API para gerenciamento de processos")
public class ProcessoController {

        private final ProcessoService processoService;

        public ProcessoController(ProcessoService processoService) {
                this.processoService = processoService;
        }

        @PostMapping
        @Operation(summary = "Abrir um novo processo")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "201", description = "Processo criado com sucesso"),
                        @ApiResponse(responseCode = "400", description = "Requisição inválida", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
                        @ApiResponse(responseCode = "409", description = "Já existe um processo com este protocolo", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
        })
        public ResponseEntity<ProcessoResponse> abrirProcesso(@RequestBody @Valid AbrirProcessoRequest request,
                        UriComponentsBuilder uriBuilder) {

                this.processoService.abrir(request.numProtocolo(), request.assunto());
                Optional<Processo> processo = this.processoService
                                .buscarPorProtocolo(new Protocolo(request.numProtocolo()));
                Processo processoSalvo = processo.orElseThrow(() -> new ProcessoNotFoundException(
                                "Processo não encontrado para o protocolo: " + request.numProtocolo()));

                var response = ProcessoResponse.from(processoSalvo);

                var location = uriBuilder.path("/api/processos/{protocolo}")
                                .buildAndExpand(processoSalvo.getProtocolo().numero())
                                .toUri();

                return ResponseEntity.created(location).body(response);
        }

        @GetMapping("/{protocolo}")
        @Operation(summary = "Buscar um processo por protocolo")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Processo encontrado com sucesso"),
                        @ApiResponse(responseCode = "404", description = "Processo não encontrado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
        })
        public ResponseEntity<ProcessoResponse> buscarPorProtocolo(@PathVariable String protocolo) {
                var response = this.buscarProcessoResponse(protocolo);

                return ResponseEntity.ok(response);
        }

        @PostMapping("/{protocolo}/encaminhamentos")
        @Operation(summary = "Encaminhar um processo")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Processo encaminhado com sucesso"),
                        @ApiResponse(responseCode = "404", description = "Processo não encontrado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
                        @ApiResponse(responseCode = "400", description = "Requisição inválida", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
                        @ApiResponse(responseCode = "422", description = "Transição de estado inválida", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
        })
        public ResponseEntity<ProcessoResponse> encaminhar(@PathVariable String protocolo,
                        @RequestBody @Valid EncaminharProcessoRequest request) {
                this.processoService.encaminhar(protocolo, request.setorDestino(), request.analista(),
                                request.despacho());
                var response = this.buscarProcessoResponse(protocolo);

                return ResponseEntity.ok(response);
        }

        @PostMapping("/{protocolo}/deferimento")
        @Operation(summary = "Deferir um processo")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Processo deferido com sucesso"),
                        @ApiResponse(responseCode = "404", description = "Processo não encontrado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
                        @ApiResponse(responseCode = "400", description = "Requisição inválida", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
                        @ApiResponse(responseCode = "422", description = "Transição de estado inválida", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
        })
        public ResponseEntity<ProcessoResponse> deferir(@PathVariable String protocolo,
                        @RequestBody @Valid DeferirProcessoRequest request) {
                this.processoService.deferir(protocolo, request.parecer());

                var response = this.buscarProcessoResponse(protocolo);

                return ResponseEntity.ok(response);
        }

        @PostMapping("/{protocolo}/indeferimento")
        @Operation(summary = "Indeferir um processo")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Processo indeferido com sucesso"),
                        @ApiResponse(responseCode = "404", description = "Processo não encontrado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
                        @ApiResponse(responseCode = "400", description = "Requisição inválida", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
                        @ApiResponse(responseCode = "422", description = "Transição de estado inválida", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
        })
        public ResponseEntity<ProcessoResponse> indeferir(@PathVariable String protocolo,
                        @RequestBody @Valid IndeferirProcessoRequest request) {
                this.processoService.indeferir(protocolo, request.motivo());

                var response = this.buscarProcessoResponse(protocolo);

                return ResponseEntity.ok(response);
        }

        private ProcessoResponse buscarProcessoResponse(String protocolo) {
                Optional<Processo> processo = this.processoService.buscarPorProtocolo(new Protocolo(protocolo));
                return processo.map(ProcessoResponse::from)
                                .orElseThrow(() -> new ProcessoNotFoundException(protocolo));
        }

}
