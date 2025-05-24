package com.f4ken0name.github.ownerservice.repositories;

import com.f4ken0name.github.ownerservice.models.Owner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
public interface OwnerRepository extends JpaRepository<Owner, Long> {

    @Query("SELECT o FROM Owner o WHERE " +
            "(:name IS NULL OR :name = '' OR LOWER(o.name) LIKE LOWER(CONCAT('%', :name, '%')))")
    Page<Owner> findByNameContaining(@Param("name") String name, Pageable pageable);

    @Query("SELECT o FROM Owner o WHERE " +
            "(:startDate IS NULL OR :endDate IS NULL OR " +
            "(:startDate <= :endDate AND o.birthday BETWEEN :startDate AND :endDate))")
    Page<Owner> findByBirthdayBetween(
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate,
            Pageable pageable);

    @Query("SELECT o FROM Owner o ORDER BY o.name ASC")
    Page<Owner> findAllSortedByName(Pageable pageable);

    @Query("SELECT o FROM Owner o ORDER BY o.birthday DESC")
    Page<Owner> findAllSortedByBirthday(Pageable pageable);

    @Query("SELECT o FROM Owner o WHERE " +
            "(COALESCE(:name, '') = '' OR LOWER(o.name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
            "AND (:startDate IS NULL OR o.birthday >= :startDate) " +
            "AND (:endDate IS NULL OR o.birthday <= :endDate)")
    Page<Owner> findWithFilters(
            @Param("name") String name,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate,
            Pageable pageable);
}