package com.processoflow.web.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AbrirProcessoRequest(
                @NotBlank String numProtocolo,
                @NotBlank @Size(min = 1, max = 40) String assunto) {
}
