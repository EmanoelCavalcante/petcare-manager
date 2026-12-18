
package com.consultapet.petcare.pet.domain.model;

import com.consultapet.petcare.client.domain.model.Cliente;
import com.consultapet.petcare.pet.domain.valueObject.DadosPet;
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
public class Pet {

    // ATRIBUTOS

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nomePet;

    @Column(nullable = false)
    private String especie;

    private String raca;

    private BigDecimal peso;

    private Integer idadeEstimada;

    private LocalDate dataEstimativa;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;


    // CONSTRUTORES

    protected Pet() {
        // Exigido pelo JPA
    }

    public Pet(DadosPet dados, LocalDate hoje) {
        substituirDados(dados, hoje);
    }


    // COMPORTAMENTOS DO DOMÍNIO

    public Integer calcularIdadeAtual(LocalDate hoje) {
        if (idadeEstimada == null || dataEstimativa == null) {
            return null;
        }

        if (hoje == null || hoje.isBefore(dataEstimativa)) {
            throw new IllegalArgumentException(
                    "A data de consulta não pode ser anterior à estimativa."
            );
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

    public void atualizarTutor(Cliente novoTutor) {
        this.cliente = novoTutor;
    }

    // PATCH - Atualização parcial
    public void atualizarDados(
            String nomePet,
            String especie,
            String raca,
            BigDecimal peso,
            Integer idadeEstimada,
            LocalDate dataEstimativa,
            LocalDate hoje
    ) {
        // 1. Validar e normalizar os dados informados
        String nomeValidado = nomePet != null
                ? validarTextoObrigatorio(nomePet, "nomePet")
                : this.nomePet;

        String especieValidada = especie != null
                ? validarTextoObrigatorio(especie, "especie")
                : this.especie;

        validarPeso(peso);
        validarIdade(idadeEstimada);
        validarDataEstimativa(dataEstimativa, hoje);

        if (idadeEstimada == null
                && dataEstimativa != null
                && this.idadeEstimada == null) {
            throw new IllegalArgumentException(
                    "Não é possível informar uma data de estimativa sem uma idade."
            );
        }

        // 2. Atualizar somente os atributos informados
        this.nomePet = nomeValidado;
        this.especie = especieValidada;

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

    // PUT - Substituição completa
    public void substituirDados(DadosPet dados, LocalDate hoje) {
        if (dados == null) {
            throw new IllegalArgumentException(
                    "Os dados do pet são obrigatórios."
            );
        }

        // 1. Validar e normalizar os dados
        String nomeValidado = validarTextoObrigatorio(
                dados.nomePet(), "nomePet"
        );

        String especieValidada = validarTextoObrigatorio(
                dados.especie(), "especie"
        );

        String racaNormalizada = normalizarTextoOpcional(
                dados.raca()
        );

        validarPeso(dados.peso());
        validarIdade(dados.idadeEstimada());
        validarDataEstimativa(dados.dataEstimativa(), hoje);

        if (dados.idadeEstimada() == null
                && dados.dataEstimativa() != null) {
            throw new IllegalArgumentException(
                    "Não é possível informar uma data de estimativa sem uma idade."
            );
        }

        // 2. Substituir todos os atributos cadastrais
        this.nomePet = nomeValidado;
        this.especie = especieValidada;
        this.raca = racaNormalizada;
        this.peso = dados.peso();
        this.idadeEstimada = dados.idadeEstimada();

        this.dataEstimativa = dados.idadeEstimada() != null
                ? (dados.dataEstimativa() != null
                ? dados.dataEstimativa()
                : hoje)
                : null;
    }


    // MÉTODOS AUXILIARES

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
