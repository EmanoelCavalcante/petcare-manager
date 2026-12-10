    package com.consultapet.petcare.pet.application.service;

    import com.consultapet.petcare.client.application.exception.ClienteNaoEncontradoException;
    import com.consultapet.petcare.client.application.port.out.ClienteRepositoryPortOut;
    import com.consultapet.petcare.client.domain.model.Cliente;
    import com.consultapet.petcare.pet.application.dto.PetRequestDTO;
    import com.consultapet.petcare.pet.application.dto.PetResponseDTO;
    import com.consultapet.petcare.pet.application.port.out.PetRepositoryPortOut;
    import com.consultapet.petcare.pet.domain.model.Pet;
    import org.springframework.stereotype.Service;

    import java.math.BigDecimal;
    import java.time.LocalDate;
    import java.util.List;
    import java.util.Optional;

    @Service
    public class PetService {
        private final ClienteRepositoryPortOut clientePortOut;
        private final PetRepositoryPortOut petPortOut;

        public PetService(ClienteRepositoryPortOut clientePortOut, PetRepositoryPortOut petPortOut) {
            this.clientePortOut = clientePortOut;
            this.petPortOut = petPortOut;
        }

        public PetResponseDTO criar(PetRequestDTO requestDTO){
            Pet pet = petNormalizado(requestDTO);
            Pet petSalvo = salvarPet(pet);

            return PetResponseDTO.fromEntity(petSalvo);
        }

        public PetResponseDTO editar(Long id, PetRequestDTO dadosAtualizados) {
            Pet petExistente = petPortOut.buscarPorId(id)
                    .orElseThrow(() -> new IllegalArgumentException("Pet não encontrado."));

            Pet petNormalizado = petNormalizado(dadosAtualizados);

            petExistente.setNomePet(petNormalizado.getNomePet());
            petExistente.setEspecie(petNormalizado.getEspecie());
            petExistente.setRaca(petNormalizado.getRaca());
            petExistente.setCliente(petNormalizado.getCliente());
            petExistente.setPeso(petNormalizado.getPeso());
            petExistente.setIdadeEstimada(petNormalizado.getIdadeEstimada());
            petExistente.setDataEstimativa(petNormalizado.getDataEstimativa());

            return toResponse(petPortOut.salvar(petExistente));
        }

        public List<PetResponseDTO> listar(){
            return petPortOut.listar()
                    .stream()
                    .map(PetResponseDTO::fromEntity)
                    .toList();
        }



        private PetResponseDTO toResponse(Pet pet){

            Long clienteId = Optional.ofNullable(pet.getCliente())
                    .map(Cliente::getId)
                    .orElse(null);

            return new PetResponseDTO(
                    pet.getId(),
                    pet.getNomePet(),
                    clienteId,
                    pet.getRaca(),
                    pet.getEspecie(),
                    pet.getPeso(),
                    pet.getIdadeEstimada(),
                    pet.getDataEstimativa()
            );
        }

        private Pet petNormalizado(PetRequestDTO dto){
            if(dto == null){
                throw new IllegalArgumentException("Os dados do pet são obrigatórios.");
            }

            if(dto.nomePet() == null || dto.nomePet().isBlank()){
                throw new IllegalArgumentException("O nome do pet é obrigatório.");
            }
            String racaPet = Optional.ofNullable(dto.raca())
                    .map(String::strip)
                    .filter(raca -> !raca.isBlank())
                    .orElse(null);

            if (dto.peso() != null && dto.peso().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("O peso do pet deve ser maior que zero.");
            }

            if(dto.idadeEstimada() != null && dto.idadeEstimada() < 0){
                throw new IllegalArgumentException("A idade do pet não pode ser negativa.");
            }

            if(dto.especie() == null || dto.especie().isBlank()){
                throw new IllegalArgumentException("A espécie deve ser obrigatória.");
            }

            if(dto.dataEstimativa() != null &&dto.dataEstimativa().isAfter(LocalDate.now())){
                throw new IllegalArgumentException("A data de estimativa não pode ser futura.");
            }
            if(dto.idadeEstimada() == null && dto.dataEstimativa() != null){
                throw new IllegalArgumentException("Não é possível informar uma data de estimativa sem uma idade.");
            }
            LocalDate dataEstimativa = (dto.idadeEstimada() != null && dto.dataEstimativa() == null)
                    ? LocalDate.now()
                    : dto.dataEstimativa();

            Cliente cliente = Optional.ofNullable(dto.clienteId())
                    .map(id -> clientePortOut.buscarPorId(id)
                            .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente não encontrado")))
                    .orElse(null);

           Pet pet = new Pet();
            pet.setNomePet(dto.nomePet().strip());
            pet.setEspecie(dto.especie().strip());
            pet.setRaca(racaPet);
            pet.setCliente(cliente);
            pet.setPeso(dto.peso());
            pet.setIdadeEstimada(dto.idadeEstimada());
            pet.setDataEstimativa(dataEstimativa);

            return pet;
        }

        private Pet salvarPet(Pet pet){
            return petPortOut.salvar(pet);
        }

    }
