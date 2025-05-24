package com.f4ken0name.github.petservice.repositories;


import com.f4ken0name.github.petservice.dto.PetDto;
import com.f4ken0name.github.petservice.models.Pet;
import com.f4ken0name.github.petservice.utils.PetsColor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface PetRepository extends JpaRepository<Pet, Long> {

    @Query("SELECT pet FROM Pet pet WHERE (:name IS NULL OR TRIM(:name) = '' OR LOWER(pet.name) LIKE %:name%)")
    Page<Pet> findByNameContaining(@Param("name") String name, Pageable pageable);

    @Query("SELECT pet FROM Pet pet WHERE " +
            "(:startDate IS NULL OR :endDate IS NULL OR " +
            "(:startDate <= :endDate AND pet.birthday BETWEEN :startDate AND :endDate))")
    Page<Pet> findByBirthdayBetween(
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate,
            Pageable pageable);

    @Query("SELECT p FROM Pet p WHERE p.id = :id AND p.ownerId = :ownerId")
    Optional<Pet> findByIdAndOwnerId(@Param("id") Long id, @Param("ownerId") Long ownerId);

    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END " +
            "FROM Pet p WHERE p.id = :petId AND p.ownerId = :ownerId")
    boolean existsByIdAndOwnerId(@Param("petId") Long petId, @Param("ownerId") Long ownerId);

    Page<PetDto> findByColor(PetsColor color, Pageable pageable);

    Page<PetDto> findByBreed(String breed, Pageable pageable);

    @Query("SELECT p FROM Pet p WHERE p.ownerId = :ownerId")
    Page<Pet> findByOwnerId(@Param("ownerId") Long ownerId, Pageable pageable);


    @Query("SELECT pet FROM Pet pet ORDER BY pet.name ASC")
    Page<Pet> findAllSortedByName(Pageable pageable);

    @Query("SELECT pet FROM Pet pet ORDER BY pet.birthday DESC")
    Page<Pet> findAllSortedByBirthday(Pageable pageable);

    @Query("SELECT pet FROM Pet pet WHERE " +
            "(:name IS NULL OR TRIM(:name) = '' OR LOWER(pet.name) LIKE %:name%) " +
            "AND (:colors IS NULL OR pet.color IN :colors) " +
            "AND (:breeds IS NULL OR pet.breed IN :breeds) " +
            "AND (:startDate IS NULL OR :endDate IS NULL OR " +
            "(:startDate <= :endDate AND pet.birthday BETWEEN :startDate AND :endDate))")
    Page<Pet> findWithFilters(
            @Param("name") String name,
            @Param("colors") List<PetsColor> colors,
            @Param("breeds") List<String> breeds,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate,
            Pageable pageable);
}