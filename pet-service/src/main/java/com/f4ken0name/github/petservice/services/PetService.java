package com.f4ken0name.github.petservice.services;

import com.f4ken0name.PetDto;
import com.f4ken0name.github.petservice.exceptions.PetNotFoundException;
import com.f4ken0name.github.petservice.exceptions.PetFriendshipException;
import com.f4ken0name.github.petservice.models.Pet;
import com.f4ken0name.github.petservice.repositories.PetRepository;
import com.f4ken0name.PetsColor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PetService {

    private final PetRepository petRepository;

    private PetDto convertToDto(Pet pet) {
        return new PetDto(
                pet.getId(),
                pet.getName(),
                pet.getBirthday(),
                pet.getBreed(),
                pet.getColor(),
                pet.getOwnerId(),
                pet.getFriendIds()
        );
    }

    @Transactional
    public PetDto createPet(PetDto petDto, Long ownerId) {
        Pet pet = new Pet();
        pet.setName(petDto.name());
        pet.setBirthday(petDto.birthday());
        pet.setBreed(petDto.breed());
        pet.setColor(petDto.color());
        pet.setOwnerId(ownerId);

        if (petDto.friendsIds() != null) {
            validateFriendsExist(petDto.friendsIds());
            pet.setFriendIds(petDto.friendsIds());
        }
        Pet savedPet = petRepository.save(pet);
        return convertToDto(savedPet);
    }

    @Transactional
    public PetDto updatePet(Long id, PetDto petDto, Long ownerId) {
        Pet pet = petRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new PetNotFoundException("Pet not found or not owned by user"));

        pet.setName(petDto.name());
        pet.setBirthday(petDto.birthday());
        pet.setBreed(petDto.breed());
        pet.setColor(petDto.color());

        if (petDto.friendsIds() != null) {
            validateFriendsExist(petDto.friendsIds());
            pet.setFriendIds(petDto.friendsIds());
        }

        Pet updatedPet = petRepository.save(pet);
        return convertToDto(updatedPet);
    }

    @Transactional
    public void deletePet(Long id, Long ownerId) {
        Pet pet = petRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new PetNotFoundException("Pet not found or not owned by user"));

        if (!pet.getFriendIds().isEmpty()) {
            throw new PetFriendshipException("Cannot delete pet with friends. Remove friends first.");
        }

        petRepository.delete(pet);
    }

    @Transactional
    public void addFriend(Long petId, Long friendId, Long ownerId) {
        Pet pet = petRepository.findByIdAndOwnerId(petId, ownerId)
                .orElseThrow(() -> new PetNotFoundException("Pet not found or not owned by user"));

        if (!petRepository.existsById(friendId)) {
            throw new PetNotFoundException("Friend pet not found with ID: " + friendId);
        }

        if (petId.equals(friendId)) {
            throw new IllegalArgumentException("Pet cannot be friend with itself");
        }

        if (!pet.getFriendIds().contains(friendId)) {
            pet.getFriendIds().add(friendId);
            petRepository.save(pet);
        }
    }

    @Transactional
    public void removeFriend(Long petId, Long friendId, Long ownerId) {
        Pet pet = petRepository.findByIdAndOwnerId(petId, ownerId)
                .orElseThrow(() -> new PetNotFoundException("Pet not found or not owned by user"));

        pet.getFriendIds().remove(friendId);
        petRepository.save(pet);
    }

    @Transactional
    public void updateFriends(Long petId, Set<Long> friendIds, Long ownerId) {
        Pet pet = petRepository.findByIdAndOwnerId(petId, ownerId)
                .orElseThrow(() -> new PetNotFoundException("Pet not found or not owned by user"));

        if (friendIds != null) {
            validateFriendsExist(friendIds);
            pet.setFriendIds(friendIds);
            petRepository.save(pet);
        }
    }

    public Page<PetDto> getAllPets(Pageable pageable) {
        return petRepository.findAll(pageable).map(this::convertToDto);
    }

    @Transactional
    public PetDto getPetById(Long id) {
        return petRepository.findById(id)
                .map(this::convertToDto)
                .orElseThrow(() -> new PetNotFoundException("Pet not found with ID: " + id));
    }

    public Page<PetDto> searchByName(String name, Pageable pageable) {
        return petRepository.findByNameContaining(name, pageable).map(this::convertToDto);
    }

    public Page<PetDto> searchByBirthday(Date startDate, Date endDate, Pageable pageable) {
        return petRepository.findByBirthdayBetween(startDate, endDate, pageable).map(this::convertToDto);
    }

    public Page<PetDto> searchByOwnerId(Long ownerId, Pageable pageable) {
        return petRepository.findByOwnerId(ownerId, pageable).map(this::convertToDto);
    }

    public Page<PetDto> searchByColor(PetsColor color, Pageable pageable) {
        return petRepository.findByColor(color, pageable);
    }

    public Page<PetDto> searchByBreed(String breed, Pageable pageable) {
        return petRepository.findByBreed(breed, pageable);
    }

    public Page<PetDto> getAllSortedByName(Pageable pageable) {
        return petRepository.findAllSortedByName(pageable).map(this::convertToDto);
    }

    public Page<PetDto> getAllSortedByBirthday(Pageable pageable) {
        return petRepository.findAllSortedByBirthday(pageable).map(this::convertToDto);
    }

    public Page<PetDto> searchWithFilters(
            String name,
            List<PetsColor> colors,
            List<String> breeds,
            Date startDate,
            Date endDate,
            Pageable pageable) {
        return petRepository.findWithFilters(name, colors, breeds, startDate, endDate, pageable)
                .map(this::convertToDto);
    }

    public boolean checkOwnership(Long petId, Long ownerId) {
        return petRepository.findByIdAndOwnerId(petId, ownerId).isPresent();
    }

    private void validateFriendsExist(Set<Long> friendIds) {
        if (friendIds != null) {
            List<Long> missingFriends = friendIds.stream()
                    .filter(id -> !petRepository.existsById(id))
                    .toList();

            if (!missingFriends.isEmpty()) {
                throw new PetNotFoundException("Friends not found with IDs: " + missingFriends);
            }
        }
    }
    public List<PetDto> getAllPets() {
        return petRepository.findAll().stream()
                .map(this::convertToDto)
                .toList();
    }
}