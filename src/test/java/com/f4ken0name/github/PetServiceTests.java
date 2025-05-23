package com.f4ken0name.github;

import com.f4ken0name.github.dto.PetDto;
import com.f4ken0name.github.exceptions.PetNotFoundException;
import com.f4ken0name.github.exceptions.PetFriendshipException;
import com.f4ken0name.github.models.Owner;
import com.f4ken0name.github.models.Pet;
import com.f4ken0name.github.repositories.OwnerRepository;
import com.f4ken0name.github.repositories.PetRepository;
import com.f4ken0name.github.services.PetService;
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
class PetServiceTests {

    @Mock
    private PetRepository petRepository;

    @Mock
    private OwnerRepository ownerRepository;

    @InjectMocks
    private PetService petService;

    private Owner owner;
    private Pet pet;
    private PetDto petDto;
    private final Pageable pageable = PageRequest.of(0, 10);

    @BeforeEach
    void setUp() {
        owner = new Owner();
        owner.setId(1L);
        owner.setName("John Doe");

        pet = new Pet();
        pet.setId(1L);
        pet.setName("Rex");
        pet.setBreed("Labrador");
        pet.setOwner(owner);

        petDto = new PetDto(
                1L, "Rex", new Date(), "Labrador",
                PetsColor.BLACK, 1L, Set.of(2L)
        );
    }

    @Test
    void addPet_withInvalidOwner_shouldThrowException() {
        when(ownerRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> petService.addPet(petDto, 1L))
                .isInstanceOf(PetNotFoundException.class)
                .hasMessageContaining("Owner not found with ID: 1");
    }

    @Test
    void updatePet_shouldUpdateExistingPet() {
        PetDto updateDto = new PetDto(
                1L, "Max", null, "Poodle",
                PetsColor.WHITE, null, Collections.emptySet()
        );

        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));
        when(ownerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(petRepository.save(any(Pet.class))).thenReturn(pet);
        PetDto result = petService.updatePet(1L, updateDto, 1L);
        assertThat(result.name()).isEqualTo("Max");
        assertThat(result.breed()).isEqualTo("Poodle");
        assertThat(result.owner_id()).isEqualTo(1L);
        verify(petRepository).save(pet);
    }

    @Test
    void updatePet_notFound_shouldThrowException() {
        when(petRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> petService.updatePet(1L, petDto, 1L))
                .isInstanceOf(PetNotFoundException.class)
                .hasMessageContaining("Pet not found with ID: 1");
    }

    @Test
    void updatePet_withInvalidOwner_shouldThrowException() {
        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));
        when(ownerRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> petService.updatePet(1L, petDto, 1L))
                .isInstanceOf(PetNotFoundException.class)
                .hasMessageContaining("Owner not found with ID: 1");
    }
    @Test
    void deletePet_shouldDeleteExistingPet() {
        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));
        doNothing().when(petRepository).delete(pet);

        petService.deletePet(1L);

        verify(petRepository).delete(pet);
    }

    @Test
    void deletePet_withFriends_shouldThrowException() {
        Pet friend = new Pet();
        friend.setId(2L);
        pet.getFriends().add(friend);

        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));

        assertThatThrownBy(() -> petService.deletePet(1L))
                .isInstanceOf(PetFriendshipException.class)
                .hasMessageContaining("Cannot delete pet with friends");
    }

    @Test
    void addFriend_shouldAddFriend() {
        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));
        doNothing().when(petRepository).addFriend(1L, 2L);

        petService.addFriend(1L, 2L);

        verify(petRepository).addFriend(1L, 2L);
    }

    @Test
    void addFriend_petNotFound_shouldThrowException() {
        when(petRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> petService.addFriend(1L, 2L))
                .isInstanceOf(PetNotFoundException.class)
                .hasMessageContaining("Pet not found with ID: 1");
    }

    @Test
    void removeFriend_shouldRemoveFriend() {
        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));
        when(petRepository.findById(2L)).thenReturn(Optional.of(new Pet()));
        doNothing().when(petRepository).removeFriend(1L, 2L);

        petService.removeFriend(1L, 2L);

        verify(petRepository).removeFriend(1L, 2L);
    }

    @Test
    void updateFriends_shouldUpdateFriendsList() {
        Pet friend = new Pet();
        friend.setId(2L);

        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));
        when(petRepository.findById(2L)).thenReturn(Optional.of(friend));
        when(petRepository.save(any(Pet.class))).thenReturn(pet);

        petService.updateFriends(1L, List.of(2L));

        assertThat(pet.getFriends()).hasSize(1);
        assertThat(pet.getFriends().iterator().next().getId()).isEqualTo(2L);
    }

    @Test
    void searchPetById_shouldReturnPetDto() {
        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));

        PetDto result = petService.searchPetById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Rex");
    }

    @Test
    void searchByFilters_shouldApplyFilters() {
        Date startDate = new Date();
        Date endDate = new Date(System.currentTimeMillis() + 86400000); // +1 день

        when(petRepository.findWithFilters(
                eq("Rex"),
                eq(List.of(PetsColor.BLACK)),
                eq(List.of("Labrador")),
                any(Date.class),
                any(Date.class),
                eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(pet)));

        Page<PetDto> result = petService.searchByFilters(
                "Rex",
                List.of(PetsColor.BLACK),
                List.of("Labrador"),
                startDate,
                endDate,
                pageable
        );

        assertThat(result.getContent())
                .hasSize(1)
                .extracting(PetDto::name)
                .containsExactly("Rex");
    }
}