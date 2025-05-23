package com.f4ken0name.github;

import com.f4ken0name.github.models.Owner;
import com.f4ken0name.github.repositories.OwnerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class OwnerRepositoryTests {

    @Autowired
    private OwnerRepository ownerRepository;

    private Owner owner1;
    private Owner owner2;
    private final Pageable pageable = PageRequest.of(0, 10);

    @BeforeEach
    void setUp() {
        owner1 = new Owner();
        owner1.setName("John Doe");
        owner1.setBirthday(createDate(1980, 1, 1));

        owner2 = new Owner();
        owner2.setName("Jane Smith");
        owner2.setBirthday(createDate(1990, 1, 1));

        ownerRepository.saveAll(List.of(owner1, owner2));
    }

    private Date createDate(int year, int month, int day) {
        return Date.from(LocalDate.of(year, month, day)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant());
    }

    @Test
    void findByNameContaining_shouldFindOwners() {
        assertThat(ownerRepository.count()).isEqualTo(2);
        var result = ownerRepository.findByNameContaining("Doe", pageable);

        assertThat(result.getContent())
                .hasSize(1)
                .extracting(Owner::getName)
                .containsExactly("John Doe");
    }

    @Test
    void findByBirthdayBetween_shouldFilterCorrectly() {
        Date start = createDate(1970, 1, 1);
        Date end = createDate(1985, 1, 1);

        var result = ownerRepository.findByBirthdayBetween(start, end, pageable);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("John Doe");
    }

    @Test
    void findByBirthdayBetween_withInvalidRange_shouldReturnEmpty() {
        Date start = createDate(1995, 1, 1);
        Date end = createDate(1985, 1, 1);

        var result = ownerRepository.findByBirthdayBetween(start, end, pageable);
        assertThat(result.getContent()).isEmpty();
    }

    @Test
    void findAllSortedByName_shouldWork() {
        var result = ownerRepository.findAllSortedByName(pageable);
        assertThat(result.getContent())
                .extracting(Owner::getName)
                .containsExactly("Jane Smith", "John Doe");
    }

    @Test
    void findWithFilters_shouldWork() {
        Date startDate = createDate(1970, 1, 1);
        Date endDate = createDate(2000, 1, 1);
        Page<Owner> result = ownerRepository.findWithFilters(
                "Doe",
                startDate,
                endDate,
                pageable
        );

        assertThat(result.getContent())
                .hasSize(1)
                .extracting(Owner::getName)
                .containsExactly("John Doe");
    }
}