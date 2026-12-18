package com.consultapet.petcare.pet.domain.valueObject;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DadosPet(
        String nomePet,
        String especie,
        String raca,
        BigDecimal peso,
        Integer idadeEstimada,
        LocalDate dataEstimativa
) {
}