package com.processoflow.web.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record DeferirProcessoRequest(
        @NotBlank @Schema(example = "Deferido", description = "Parecer do processo") String parecer) {
}