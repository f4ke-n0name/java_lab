package com.f4ken0name.github;

import com.f4ken0name.github.dto.OwnerDto;
import com.f4ken0name.github.dto.OwnerDtoPut;
import com.f4ken0name.github.dto.PetDto;
import com.f4ken0name.github.exceptions.OwnerNotFoundException;
import com.f4ken0name.github.models.Owner;
import com.f4ken0name.github.models.Pet;
import com.f4ken0name.github.repositories.OwnerRepository;
import com.f4ken0name.github.repositories.PetRepository;
import com.f4ken0name.github.services.OwnerService;
import com.f4ken0name.github.utils.PetsColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OwnerServiceTests {

    @Mock
    private OwnerRepository ownerRepository;
    @Mock
    private PetRepository petRepository;

    @InjectMocks
    private OwnerService ownerService;

    private Owner owner;
    private OwnerDto ownerDto;
    private OwnerDtoPut ownerDtoPut;
    private final Pageable pageable = PageRequest.of(0, 10);

    @BeforeEach
    void setUp() {
        owner = new Owner();
        owner.setId(1L);
        owner.setName("John Doe");
        owner.setBirthday(new Date());

        Pet pet = new Pet();
        pet.setId(1L);
        pet.setName("Rex");
        pet.setOwner(owner);
        owner.setPets(List.of(pet));

        ownerDto = new OwnerDto(
                1L,
                "John Doe",
                new Date(),
                List.of(new PetDto(
                        1L,
                        "Rex",
                        new Date(),
                        "Labrador",
                        PetsColor.BLACK,
                        1L,
                        Collections.emptySet()
                ))
        );
        ownerDtoPut = new OwnerDtoPut(
                1L,
                ownerDto.name(),
                ownerDto.birthday(),
                List.of(1L)
        );
    }

    @Test
    void updateOwner_notFound_shouldThrowException() {
        when(ownerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ownerService.updateOwner(ownerDtoPut))
                .isInstanceOf(OwnerNotFoundException.class)
                .hasMessageContaining("Owner not found with ID: 1");
    }

    @Test
    void deleteOwner_shouldDeleteExistingOwner() {
        when(ownerRepository.findById(1L)).thenReturn(Optional.of(owner));
        doNothing().when(ownerRepository).delete(owner);

        ownerService.deleteOwner(1L);

        verify(ownerRepository).delete(owner);
    }

    @Test
    void deleteOwner_notFound_shouldThrowException() {
        when(ownerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ownerService.deleteOwner(1L))
                .isInstanceOf(OwnerNotFoundException.class);
    }
    @Test
    void searchOwnerByName_shouldReturnFilteredResults() {
        when(ownerRepository.findByNameContaining("Doe", pageable))
                .thenReturn(new PageImpl<>(List.of(owner)));

        Page<OwnerDto> result = ownerService.searchOwnerByName("Doe", pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).name()).isEqualTo("John Doe");
    }

    @Test
    void searchById_notFound_shouldThrowException() {
        when(ownerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ownerService.searchById(1L))
                .isInstanceOf(OwnerNotFoundException.class);
    }

    @Test
    void searchByBirthday_shouldReturnFilteredResults() {
        Date startDate = new Date(System.currentTimeMillis() - 100000);
        Date endDate = new Date();

        when(ownerRepository.findByBirthdayBetween(startDate, endDate, pageable))
                .thenReturn(new PageImpl<>(List.of(owner)));

        Page<OwnerDto> result = ownerService.searchByBirthday(startDate, endDate, pageable);

        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    void searchWithFilters_shouldApplyAllFilters() {
        Date startDate = new Date(System.currentTimeMillis() - 100000);
        Date endDate = new Date();

        when(ownerRepository.findWithFilters("Doe", startDate, endDate, pageable))
                .thenReturn(new PageImpl<>(List.of(owner)));

        Page<OwnerDto> result = ownerService.searchWithFilters("Doe", startDate, endDate, pageable);

        assertThat(result.getContent()).hasSize(1);
    }
}