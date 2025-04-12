package com.f4ken0name.github.services;

import com.f4ken0name.github.dto.PetDto;
import com.f4ken0name.github.models.Owner;
import com.f4ken0name.github.models.Pet;
import com.f4ken0name.github.repositories.OwnerRepository;
import com.f4ken0name.github.repositories.PetRepository;
import com.f4ken0name.github.utils.PetsColor;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PetService {
    @Autowired
    private PetRepository petRepository;
    @Autowired
    private OwnerRepository ownerRepository;

    private PetDto toDto(Pet pet) {
        return new PetDto(
                pet.getId(),
                pet.getName(),
                pet.getBirthday(),
                pet.getBreed(),
                pet.getColor(),
                pet.getOwner() != null ? pet.getOwner().getId() : null,
                pet.getFriends().stream()
                        .map(Pet::getId)
                        .collect(Collectors.toSet())
        );
    }

    public PetDto addPet(PetDto petDto) {
        Pet pet = new Pet();
        pet.setName(petDto.name());
        pet.setBirthday(petDto.birthday());
        pet.setBreed(petDto.breed());
        pet.setColor(petDto.color());
        if (petDto.owner_id() != null) {
            Owner owner = ownerRepository.findById(petDto.owner_id())
                    .orElseThrow(() -> new EntityNotFoundException("Owner not found with ID: " + petDto.owner_id()));
            pet.setOwner(owner);
        }
        if (petDto.friendsIds() != null && !petDto.friendsIds().isEmpty()) {
            pet.getFriends().addAll(
                    petDto.friendsIds().stream()
                            .map(id -> petRepository.findById(id)
                                    .orElseThrow(() -> new EntityNotFoundException("Friend not found with ID: " + id)))
                            .collect(Collectors.toSet())
            );
        }
        Pet savedPet = petRepository.save(pet);
        return toDto(savedPet);
    }

    public PetDto updatePet(Long id, PetDto petDto) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pet not found with ID: " + id));
        pet.setName(petDto.name());
        pet.setBirthday(petDto.birthday());
        pet.setBreed(petDto.breed());
        pet.setColor(petDto.color());

        if (petDto.owner_id() != null) {
            Owner owner = ownerRepository.findById(petDto.owner_id())
                    .orElseThrow(() -> new EntityNotFoundException("Owner not found with ID: " + petDto.owner_id()));
            pet.setOwner(owner);
        } else {
            pet.setOwner(null);
        }
        if (petDto.friendsIds() != null) {
            pet.getFriends().clear();
            pet.getFriends().addAll(
                    petDto.friendsIds().stream()
                            .map(friendId -> petRepository.findById(friendId)
                                    .orElseThrow(() -> new EntityNotFoundException("Friend not found with ID: " + friendId)))
                            .collect(Collectors.toSet())
            );
        }

        Pet updatedPet = petRepository.save(pet);
        return toDto(updatedPet);
    }

    public void deletePet(Long id) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pet not found with ID: " + id));

        if (!pet.getFriends().isEmpty()) {
            throw new IllegalStateException("Cannot delete pet with friends. Remove friends first.");
        }
        petRepository.delete(pet);
    }
    public void addFriend(Long petId, Long friendId) {
        if (petRepository.findById(petId).isPresent()) {
            petRepository.addFriend(petId, friendId);
        } else {
            throw new EntityNotFoundException("Pet not found with ID: " + petId);
        }
    }
    public void removeFriend(Long petId, Long friendId) {
        if (petRepository.findById(petId).isPresent() && petRepository.findById(friendId).isPresent()) {
            petRepository.removeFriend(petId, friendId);
        } else {
            throw new IllegalStateException("Pet not found with ID: " + petId + " and friend not found with ID: " + friendId);
        }
    }
    public void updateFriends(Long petId, List<Long> friendIds) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new EntityNotFoundException("Pet not found with ID: " + petId));
        pet.getFriends().clear();
        if (friendIds != null && !friendIds.isEmpty()) {
            for (Long friendId : friendIds) {
                Pet friend = petRepository.findById(friendId)
                        .orElseThrow(() -> new EntityNotFoundException("Friend not found with ID: " + friendId));
                pet.getFriends().add(friend);
            }
        }
        petRepository.save(pet);
    }
    public Page<PetDto> getAllPets(Pageable pageable) {
        return petRepository.findAll(pageable).map(this::toDto);
    }

    public Page<PetDto> searchByName(String name, Pageable pageable) {
        return petRepository.findByNameContaining(name, pageable).map(this::toDto);
    }

    public PetDto searchPetById(Long id) {
        Pet pet = petRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Pet not found"));
        return toDto(pet);
    }

    public Page<PetDto> searchByBirthday(Date startDate, Date endDate, Pageable pageable) {
        return petRepository.findByBirthdayBetween(startDate, endDate, pageable).map(this::toDto);
    }

    public Page<PetDto> searchByOwnerId(Long ownerId, Pageable pageable) {
        return petRepository.findByOwnerId(ownerId, pageable);
    }

    public Page<PetDto> searchByColor(PetsColor color, Pageable pageable) {
        return petRepository.findByColor(color, pageable);
    }

    public Page<PetDto> searchByBreed(String breed, Pageable pageable) {
        return petRepository.findByBreed(breed, pageable);
    }

    public Page<PetDto> searchByFriends(List<Long> friends, Pageable pageable) {
        return petRepository.findByFriends(friends, pageable).map(this::toDto);
    }

    public Page<PetDto> getAllSortedByName(Pageable pageable) {
        return petRepository.findAllSortedByName(pageable).map(this::toDto);
    }

    public Page<PetDto> getAllSortedByBirthday(Pageable pageable) {
        return petRepository.findAllSortedByBirthday(pageable).map(this::toDto);
    }

    public Page<PetDto> searchByFilters(String name, List<PetsColor> colors, List<String> breeds, Date startDate, Date endDate, Pageable pageable) {
        return petRepository.findWithFilters(name, colors, breeds, startDate, endDate, pageable).map(this::toDto);
    }
}
