package com.f4ken0name.github.services;

import com.f4ken0name.github.dto.OwnerDto;
import com.f4ken0name.github.dto.PetDto;
import com.f4ken0name.github.models.Owner;
import com.f4ken0name.github.models.Pet;
import com.f4ken0name.github.repositories.OwnerRepository;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.expression.ExpressionException;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Setter
public class OwnerService {
    @Autowired
    private OwnerRepository ownerRepository;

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

    public OwnerDto addOwner(OwnerDto ownerDto) {
        Owner owner = new Owner();
        owner.setName(ownerDto.name());
        owner.setBirthday(ownerDto.birthday());
        if (ownerDto.pets() != null) {
            owner.setPets(ownerDto.pets().stream()
                    .map(this::toEntity)
                    .peek(pet -> pet.setOwner(owner))
                    .toList());
        }
        Owner savedOwner = ownerRepository.save(owner);
        return toDto(savedOwner);
    }

    public OwnerDto updateOwner(Long id, OwnerDto updatedOwnerDto) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new ExpressionException("Owner not found with ID: " + id));

        owner.setName(updatedOwnerDto.name());
        owner.setBirthday(updatedOwnerDto.birthday());
        if (updatedOwnerDto.pets() != null) {
            owner.getPets().clear();
            owner.setPets(updatedOwnerDto.pets().stream()
                    .map(this::toEntity)
                    .peek(pet -> pet.setOwner(owner))
                    .toList());
        }
        Owner updatedOwner = ownerRepository.save(owner);
        return toDto(updatedOwner);
    }

    public void deleteOwner(Long id) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new ExpressionException("Owner not found with ID: " + id));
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
                .orElseThrow(() -> new ExpressionException("Owner not found with ID: " + id));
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
