package com.processoflow.web.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AbrirProcessoRequest(
                @NotBlank @Schema(example = "12345678900", description = "Número do protocolo do processo") String numProtocolo,
                @NotBlank @Size(min = 1, max = 100) @Schema(example = "1.001 - Pedido de Licença para Construção Civil", description = "Assunto do processo") String assunto) {
}
