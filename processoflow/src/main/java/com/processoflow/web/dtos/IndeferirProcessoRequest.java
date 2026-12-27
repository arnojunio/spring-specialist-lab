package com.processoflow.web.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record IndeferirProcessoRequest(
        @NotBlank @Schema(example = "Não foi possível deferir o processo", description = "Motivo do indeferimento") String motivo) {
}
