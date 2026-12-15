package com.consultapet.petcare.pet;
import com.consultapet.petcare.client.application.dto.ClienteRequestDTO;
import com.consultapet.petcare.client.application.dto.ClienteResponseDTO;
import com.consultapet.petcare.client.application.port.out.ClienteRepositoryPortOut;
import com.consultapet.petcare.client.domain.model.Cliente;
import com.consultapet.petcare.pet.application.dto.PetRequestDTO;
import com.consultapet.petcare.pet.application.port.out.PetRepositoryPortOut;
import com.consultapet.petcare.pet.application.service.PetService;
import com.consultapet.petcare.pet.domain.model.Pet;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PetServiceTest {

    private final PetRepositoryPortOut petRepositoryPortOut = mock(PetRepositoryPortOut.class);
    private final ClienteRepositoryPortOut clienteRepositoryPortOut = mock(ClienteRepositoryPortOut.class);

    private final PetService petService = new PetService(clienteRepositoryPortOut, petRepositoryPortOut);

    @Test
    void deveRejeitarPetSemNome(){
        PetRequestDTO dto = new PetRequestDTO(null,
                null,
                "Cachorro",
                "Pitbull",
                BigDecimal.valueOf(22),
                2,
                LocalDate.of(2024, 12,15 ));

        assertThrows(IllegalArgumentException.class, () -> petService.criar(dto));

        verify(petRepositoryPortOut, never()).salvar(any(Pet.class));
    }


}
