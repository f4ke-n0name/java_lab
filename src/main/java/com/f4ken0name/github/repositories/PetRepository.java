package com.f4ken0name.github.repositories;

import com.f4ken0name.github.models.Pet;
import com.f4ken0name.github.utils.PetsColor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface PetRepository extends PagingAndSortingRepository<Pet, Long> {
    @Query("SELECT pet FROM Pet pet WHERE (:name IS NULL OR LOWER(pet.name) LIKE %:name%)")
    Page<Pet> findByNameContaining(@Param("name") String name, Pageable pageable);

    Page<Pet> findByBirthdayBetween(Date startDate, Date endDate, Pageable pageable);

    Page<Pet> findByOwnerId(Long ownerId, Pageable pageable);

    Page<Pet> findByColor(PetsColor color, Pageable pageable);

    Page<Pet> findByBreed(String breed, Pageable pageable);

    @Query("SELECT pet FROM Pet pet JOIN pet.friends friend WHERE friend.id IN :friendIds")
    Page<Pet> findByFriends(@Param("friendIds") List<Long> friendIds, Pageable pageable);

    @Query("SELECT pet FROM Pet pet WHERE SIZE(pet.friends) > :minFriendsCount")
    Page<Pet> findByMinFriendsCount(@Param("minFriendsCount") int minFriendsCount, Pageable pageable);

    Page<Pet> findAllSortedByName(Pageable pageable);

    Page<Pet> findAllSortedByBirthday(Pageable pageable);

    // Комбинированный поиск
    @Query("SELECT pet FROM Pet pet WHERE (:name IS NULL OR LOWER(pet.name) LIKE %:name%) " +
            "AND (:colors IS NULL OR pet.color IN :colors) " +
            "AND (:breeds IS NULL OR pet.breed IN :breeds) " +
            "AND (:startDate IS NULL OR pet.birthday >= :startDate) " +
            "AND (:endDate IS NULL OR pet.birthday <= :endDate)")
    Page<Pet> findWithFilters(
            @Param("name") String name,
            @Param("colors") List<PetsColor> colors,
            @Param("breeds") List<String> breeds,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate,
            Pageable pageable);
}
