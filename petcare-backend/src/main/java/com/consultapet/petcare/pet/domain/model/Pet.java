package com.consultapet.petcare.pet.domain.model;

import com.consultapet.petcare.client.domain.model.Cliente;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Entity
@Table(name = "pets")
@Getter
@Setter
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nomePet;

    private BigDecimal peso;

    private String raca;

    @Column(nullable = false)
    private String especie;

    private Integer idadeEstimada;

    private LocalDate dataEstimativa;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    public Integer calcularIdadeAtual(LocalDate hoje) {
        if (idadeEstimada == null || dataEstimativa == null) {
            return null;
        }

        long anosCorridos = ChronoUnit.YEARS.between(
                dataEstimativa,
                hoje
        );

        return Math.addExact(
                idadeEstimada,
                Math.toIntExact(anosCorridos)
        );
    }

    public void atualizarDados(
            String nomePet,
            String especie,
            String raca,
            BigDecimal peso,
            Integer idadeEstimada,
            LocalDate dataEstimativa,
            LocalDate hoje
    ) {
        // Validações dos campos informados
        if (nomePet != null) {
            validarTextoObrigatorio(nomePet, "nomePet");
        }

        if (especie != null) {
            validarTextoObrigatorio(especie, "especie");
        }

        validarPeso(peso);
        validarIdade(idadeEstimada);
        validarDataEstimativa(dataEstimativa, hoje);

        if (idadeEstimada == null && dataEstimativa != null
                && this.idadeEstimada == null) {
            throw new IllegalArgumentException(
                    "Não é possível informar uma data de estimativa sem uma idade."
            );
        }

        // Atualização dos atributos
        if (nomePet != null) {
            this.nomePet = validarTextoObrigatorio(nomePet, "nomePet");
        }

        if (especie != null) {
            this.especie = validarTextoObrigatorio(especie, "especie");
        }

        if (raca != null) {
            this.raca = normalizarTextoOpcional(raca);
        }

        if (peso != null) {
            this.peso = peso;
        }

        if (idadeEstimada != null) {
            this.idadeEstimada = idadeEstimada;
            this.dataEstimativa = dataEstimativa != null
                    ? dataEstimativa
                    : hoje;
        } else if (dataEstimativa != null) {
            this.dataEstimativa = dataEstimativa;
        }
    }

    private String validarTextoObrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(
                    "O campo " + campo + " é obrigatório."
            );
        }

        return valor.strip();
    }

    private String normalizarTextoOpcional(String valor) {
        return Optional.ofNullable(valor)
                .map(String::strip)
                .filter(opcional -> !opcional.isBlank())
                .orElse(null);
    }

    private void validarPeso(BigDecimal peso) {
        if (peso != null && peso.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "O peso do pet deve ser maior que zero."
            );
        }
    }

    private void validarIdade(Integer idadeEstimada) {
        if (idadeEstimada != null && idadeEstimada < 0) {
            throw new IllegalArgumentException(
                    "A idade do pet não pode ser negativa."
            );
        }
    }

    private void validarDataEstimativa(
            LocalDate dataEstimativa,
            LocalDate hoje
    ) {
        if (dataEstimativa != null && dataEstimativa.isAfter(hoje)) {
            throw new IllegalArgumentException(
                    "A data de estimativa não pode ser futura."
            );
        }
    }
}