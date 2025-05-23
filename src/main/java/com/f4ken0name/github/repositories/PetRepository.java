package com.f4ken0name.github.repositories;

import com.f4ken0name.github.dto.PetDto;
import com.f4ken0name.github.models.Pet;
import com.f4ken0name.github.utils.PetsColor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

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

    @Query("SELECT pet FROM Pet pet WHERE " +
            "(:ownerId IS NULL OR :ownerId >= 0 AND pet.owner.id = :ownerId)")
    Page<PetDto> findByOwnerId(@Param("ownerId") Long ownerId, Pageable pageable);

    Page<PetDto> findByColor(PetsColor color, Pageable pageable);

    Page<PetDto> findByBreed(String breed, Pageable pageable);

    @Modifying
    @Query(value = "INSERT INTO pet_friends (pet_id, friend_id) " +
            "SELECT :petId, :friendId " +
            "WHERE :petId <> :friendId", nativeQuery = true)
    void addFriend(@Param("petId") Long petId, @Param("friendId") Long friendId);

    @Modifying
    @Query(value = "DELETE FROM pet_friends WHERE pet_id = :petId AND friend_id = :friendId", nativeQuery = true)
    void removeFriend(@Param("petId") Long petId, @Param("friendId") Long friendId);

    @Query("SELECT pet FROM Pet pet JOIN pet.friends friend WHERE friend.id IN :friendIds")
    Page<Pet> findByFriends(@Param("friendIds") List<Long> friendIds, Pageable pageable);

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