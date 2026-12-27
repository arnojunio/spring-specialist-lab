package com.processoflow.web.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record EncaminharProcessoRequest(
                @NotBlank @Schema(example = "Secretaria de Obras", description = "Setor de destino do processo") String setorDestino,
                @NotBlank @Schema(example = "José da Silva", description = "Analista responsável pelo processo") String analista,
                @NotBlank @Schema(example = "Encaminhando processo", description = "Despacho do processo") String despacho) {
}
