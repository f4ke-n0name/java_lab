package com.f4ken0name.github.repositories;

import com.f4ken0name.github.dto.OwnerDto;
import com.f4ken0name.github.models.Owner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
public interface OwnerRepository extends PagingAndSortingRepository<Owner, Long>, CrudRepository<Owner, Long> {
    Page<Owner> findByNameContaining(String name, Pageable pageable);

    @Query("SELECT owner FROM Owner owner WHERE owner.birthday BETWEEN :startDate AND :endDate")
    Page<Owner> findByBirthdayBetween(Date startDate, Date endDate, Pageable pageable);

    @Query("SELECT owner FROM Owner owner ORDER BY owner.name ASC")
    Page<Owner> findAllSortedByName(Pageable pageable);

    @Query("SELECT owner FROM Owner owner ORDER BY owner.birthday DESC")
    Page<Owner> findAllSortedByBirthday(Pageable pageable);

    @Query("SELECT owner FROM Owner owner ORDER BY SIZE(owner.pets) DESC")
    Page<Owner> findAllSortedByPetsCount(Pageable pageable);

    @Query("SELECT owner FROM Owner owner WHERE " +
            "(:name IS NULL OR LOWER(owner.name) LIKE %:name%) " +
            "AND (:startDate IS NULL OR owner.birthday >= :startDate) " +
            "AND (:endDate IS NULL OR owner.birthday <= :endDate)")
    Page<Owner> findWithFilters(
            @Param("name") String name,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate,
            Pageable pageable);

}
