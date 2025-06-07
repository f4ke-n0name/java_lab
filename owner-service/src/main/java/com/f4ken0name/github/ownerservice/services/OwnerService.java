package com.f4ken0name.github.ownerservice.services;

import com.f4ken0name.github.ownerservice.dto.OwnerDto;
import com.f4ken0name.github.ownerservice.exceptions.OwnerNotFoundException;
import com.f4ken0name.github.ownerservice.models.Owner;
import com.f4ken0name.github.ownerservice.repositories.OwnerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OwnerService {

    private final OwnerRepository ownerRepository;
    private OwnerDto toDto(Owner owner) {
        return new OwnerDto(
                owner.getId(),
                owner.getName(),
                owner.getBirthday(),
                owner.getPetIds()
        );
    }

    @Transactional
    public OwnerDto addOwner(OwnerDto ownerDto) {
        Owner owner = new Owner();
        owner.setName(ownerDto.name());
        owner.setBirthday(ownerDto.birthday());
        owner.setPetIds(ownerDto.pets());

        Owner savedOwner = ownerRepository.save(owner);
        return toDto(savedOwner);
    }

    @Transactional
    public OwnerDto updateOwner(OwnerDto updatedOwnerDto) {
        Owner owner = ownerRepository.findById(updatedOwnerDto.id())
                .orElseThrow(() -> new OwnerNotFoundException(updatedOwnerDto.id()));

        owner.setName(updatedOwnerDto.name());
        owner.setBirthday(updatedOwnerDto.birthday());
        owner.setPetIds(updatedOwnerDto.pets());
        Owner updatedOwner = ownerRepository.save(owner);
        return toDto(updatedOwner);
    }
    @Transactional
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
    public Page<OwnerDto> searchWithFilters(String name, Date startDate, Date endDate, Pageable pageable) {
        return ownerRepository.findWithFilters(name, startDate, endDate, pageable).map(this::toDto);
    }
    public List<OwnerDto> getAllOwners() {
        return ownerRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }
}