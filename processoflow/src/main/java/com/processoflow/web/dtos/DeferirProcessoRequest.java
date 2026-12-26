package com.processoflow.web.dtos;

import jakarta.validation.constraints.NotBlank;

public record DeferirProcessoRequest(
                @NotBlank String parecer) {
}
