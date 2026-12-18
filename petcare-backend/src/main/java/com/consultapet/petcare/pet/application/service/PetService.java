
package com.consultapet.petcare.pet.application.service;

import com.consultapet.petcare.client.application.exception.ClienteNaoEncontradoException;
import com.consultapet.petcare.client.application.port.out.ClienteRepositoryPortOut;
import com.consultapet.petcare.client.domain.model.Cliente;
import com.consultapet.petcare.pet.application.dto.PetRequestDTO;
import com.consultapet.petcare.pet.application.dto.PetResponseDTO;
import com.consultapet.petcare.pet.application.dto.PetUpdateDTO;
import com.consultapet.petcare.pet.application.exception.PetNaoEncontradoException;
import com.consultapet.petcare.pet.application.port.out.PetRepositoryPortOut;
import com.consultapet.petcare.pet.domain.model.Pet;
import com.consultapet.petcare.pet.domain.valueObject.DadosPet;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class PetService {

    private final ClienteRepositoryPortOut clientePortOut;
    private final PetRepositoryPortOut petPortOut;
    private final Clock clock;

    public PetService(
            ClienteRepositoryPortOut clientePortOut,
            PetRepositoryPortOut petPortOut,
            Clock clock
    ) {
        this.clientePortOut = clientePortOut;
        this.petPortOut = petPortOut;
        this.clock = clock;
    }

    // CREATE
    public PetResponseDTO criar(PetRequestDTO dto) {
        validarRequest(dto);

        DadosPet dados = criarDadosPet(dto);

        Pet pet = new Pet(dados, LocalDate.now(clock));

        Cliente tutor = buscarTutorOpcional(dto.clienteId());
        pet.atualizarTutor(tutor);

        return PetResponseDTO.fromEntity(
                petPortOut.salvar(pet)
        );
    }

    // READ
    public List<PetResponseDTO> listar() {
        return petPortOut.listar()
                .stream()
                .map(PetResponseDTO::fromEntity)
                .toList();
    }

    public PetResponseDTO buscarPorId(Long id) {
        return PetResponseDTO.fromEntity(
                buscarPetPorId(id)
        );
    }

    // PUT - Substituição completa
    public PetResponseDTO editar(Long id, PetRequestDTO dto) {
        validarRequest(dto);

        Pet pet = buscarPetPorId(id);
        DadosPet dados = criarDadosPet(dto);

        Cliente tutor = buscarTutorOpcional(dto.clienteId());

        pet.substituirDados(dados, LocalDate.now(clock));
        pet.atualizarTutor(tutor);

        return PetResponseDTO.fromEntity(
                petPortOut.salvar(pet)
        );
    }

    // PATCH - Atualização parcial do animal
    public PetResponseDTO atualizar(Long id, PetUpdateDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException(
                    "Os dados de atualização são obrigatórios."
            );
        }

        Pet pet = buscarPetPorId(id);

        pet.atualizarDados(
                dto.nomePet(),
                dto.especie(),
                dto.raca(),
                dto.peso(),
                dto.idadeEstimada(),
                dto.dataEstimativa(),
                LocalDate.now(clock)
        );

        return PetResponseDTO.fromEntity(
                petPortOut.salvar(pet)
        );
    }

    // PATCH - Atualização do tutor
    public PetResponseDTO atualizarTutor(
            Long petId,
            Long clienteId
    ) {
        Pet pet = buscarPetPorId(petId);
        Cliente tutor = buscarTutorOpcional(clienteId);

        pet.atualizarTutor(tutor);

        return PetResponseDTO.fromEntity(
                petPortOut.salvar(pet)
        );
    }

    // DELETE
    public void deletar(Long id) {
        buscarPetPorId(id);
        petPortOut.deletar(id);
    }

    // MÉTODOS AUXILIARES

    private void validarRequest(PetRequestDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException(
                    "Os dados do pet são obrigatórios."
            );
        }
    }

    private DadosPet criarDadosPet(PetRequestDTO dto) {
        return new DadosPet(
                dto.nomePet(),
                dto.especie(),
                dto.raca(),
                dto.peso(),
                dto.idadeEstimada(),
                dto.dataEstimativa()
        );
    }

    private Cliente buscarTutorOpcional(Long clienteId) {
        return Optional.ofNullable(clienteId)
                .map(id -> clientePortOut.buscarPorId(id)
                        .orElseThrow(() ->
                                new ClienteNaoEncontradoException(
                                        "Cliente não encontrado."
                                )))
                .orElse(null);
    }

    private Pet buscarPetPorId(Long id) {
        return petPortOut.buscarPorId(id)
                .orElseThrow(() ->
                        new PetNaoEncontradoException(
                                "Pet não encontrado: " + id
                        ));
    }
}
