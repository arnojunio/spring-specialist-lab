package com.processoflow.web.dtos;

import jakarta.validation.constraints.NotBlank;

public record EncaminharProcessoRequest(
        @NotBlank String setorDestino,
        @NotBlank String analista,
        @NotBlank String despacho) {
}
