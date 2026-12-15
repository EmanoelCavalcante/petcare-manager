package com.consultapet.petcare.shared.infrastructure.web.exception;

    public record ErrorResponseDTO(
            String mensagem,
            int status
    ) {
}
