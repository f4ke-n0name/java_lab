package com.f4ken0name.github.services;

import com.f4ken0name.github.dto.OwnerDto;
import com.f4ken0name.github.dto.OwnerDtoPut;
import com.f4ken0name.github.dto.PetDto;
import com.f4ken0name.github.exceptions.OwnerNotFoundException;
import com.f4ken0name.github.models.Owner;
import com.f4ken0name.github.models.Pet;
import com.f4ken0name.github.repositories.OwnerRepository;
import com.f4ken0name.github.repositories.PetRepository;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Setter
public class OwnerService {
    private OwnerRepository ownerRepository;
    private PetRepository petRepository;

    private OwnerDto toDto(Owner owner) {
        List<PetDto> petDto = owner.getPets().stream()
                .map(pet -> new PetDto(
                        pet.getId(),
                        pet.getName(),
                        pet.getBirthday(),
                        pet.getBreed(),
                        pet.getColor(),
                        pet.getOwner().getId(),
                        pet.getFriends().stream().map(Pet::getId).collect(Collectors.toSet())
                ))
                .toList();

        return new OwnerDto(
                owner.getId(),
                owner.getName(),
                owner.getBirthday(),
                petDto
        );
    }

    @Autowired
    public OwnerService(OwnerRepository ownerRepository) {
        this.ownerRepository = ownerRepository;
    }

    public OwnerDto addOwner(OwnerDtoPut ownerDto) {
        Owner owner = new Owner();
        owner.setName(ownerDto.name());
        owner.setBirthday(ownerDto.birthday());

        if (ownerDto.pets() != null && !ownerDto.pets().isEmpty()) {
            List<Pet> pets = new ArrayList<>();
            petRepository.findAllById(ownerDto.pets()).forEach(pets::add);
            if (pets.size() != ownerDto.pets().size()) {
                throw new IllegalArgumentException("Some pets not found");
            }

            pets.forEach(pet -> pet.setOwner(owner));
            owner.setPets(pets);
        }

        Owner savedOwner = ownerRepository.save(owner);
        return toDto(savedOwner);
    }

    public OwnerDto updateOwner(OwnerDtoPut updatedOwnerDto) {
        Owner owner = ownerRepository.findById(updatedOwnerDto.id())
                .orElseThrow(() -> new OwnerNotFoundException(updatedOwnerDto.id()));
        owner.setName(updatedOwnerDto.name());
        owner.setBirthday(updatedOwnerDto.birthday());
        if (updatedOwnerDto.pets() != null) {
            List<Pet> existingPets = new ArrayList<>();
            petRepository.findAllById(updatedOwnerDto.pets()).forEach(existingPets::add);
            if (existingPets.size() != updatedOwnerDto.pets().size()) {
                List<Long> foundIds = existingPets.stream().map(Pet::getId).toList();
                List<Long> notFoundIds = updatedOwnerDto.pets().stream()
                        .filter(id -> !foundIds.contains(id))
                        .toList();
            }
            existingPets.forEach(pet -> pet.setOwner(owner));
            owner.setPets(existingPets);
        } else {
            owner.getPets().forEach(pet -> pet.setOwner(null));
            owner.setPets(Collections.emptyList());
        }
        Owner updatedOwner = ownerRepository.save(owner);
        return toDto(updatedOwner);
    }

    public void deleteOwner(Long id) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new OwnerNotFoundException("Owner not found with ID: " + id));
        ownerRepository.delete(owner);
    }

    public Page<OwnerDto> getAllOwners(Pageable pageable) {
        return ownerRepository.findAll(pageable).map(this::toDto);
    }

    public Page<OwnerDto> searchOwnerByName(String name, Pageable pageable) {
        return ownerRepository.findByNameContaining(name, pageable).map(this::toDto);
    }

    public OwnerDto searchById(Long id) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new OwnerNotFoundException("Owner not found with ID: " + id));
        return toDto(owner);
    }

    public Page<OwnerDto> searchByBirthday(Date startDate, Date endDate, Pageable pageable) {
        return ownerRepository.findByBirthdayBetween(startDate, endDate, pageable).map(this::toDto);
    }

    public Page<OwnerDto> getAllSortedByName(Pageable pageable) {
        return ownerRepository.findAllSortedByName(pageable).map(this::toDto);
    }

    public Page<OwnerDto> getAllSortedByBirthday(Pageable pageable) {
        return ownerRepository.findAllSortedByBirthday(pageable).map(this::toDto);
    }

    public Page<OwnerDto> getAllSortedByPetsCount(Pageable pageable) {
        return ownerRepository.findAllSortedByPetsCount(pageable).map(this::toDto);
    }

    public Page<OwnerDto> searchWithFilters(String name, Date startDate, Date endDate, Pageable pageable) {
        return ownerRepository.findWithFilters(name, startDate, endDate, pageable).map(this::toDto);
    }

    private Pet toEntity(PetDto petDto) {
        Pet pet = new Pet();
        pet.setId(petDto.id());
        pet.setName(petDto.name());
        pet.setBirthday(petDto.birthday());
        pet.setBreed(petDto.breed());
        pet.setColor(petDto.color());
        return pet;
    }
}
