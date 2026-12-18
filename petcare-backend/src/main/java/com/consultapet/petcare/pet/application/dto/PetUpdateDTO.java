package com.consultapet.petcare.pet.application.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PetUpdateDTO(
        String nomePet,
        String raca,
        String especie,
        BigDecimal peso,
        Integer idadeEstimada,
        LocalDate dataEstimativa
) {
}
