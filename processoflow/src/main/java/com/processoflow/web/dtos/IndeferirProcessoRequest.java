package com.processoflow.web.dtos;

import jakarta.validation.constraints.NotBlank;

public record IndeferirProcessoRequest(
                @NotBlank String motivo) {
}
