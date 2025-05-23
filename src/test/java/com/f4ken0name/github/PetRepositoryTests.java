package com.f4ken0name.github;

import com.f4ken0name.github.dto.PetDto;
import com.f4ken0name.github.models.Owner;
import com.f4ken0name.github.models.Pet;
import com.f4ken0name.github.repositories.OwnerRepository;
import com.f4ken0name.github.repositories.PetRepository;
import com.f4ken0name.github.utils.PetsColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class PetRepositoryTests {

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private OwnerRepository ownerRepository;

    private Owner owner;
    private Pet pet1;
    private Pet pet2;
    private final Pageable pageable = PageRequest.of(0, 10);

    @BeforeEach
    void setUp() {
        owner = new Owner();
        owner.setName("John Doe");
        ownerRepository.save(owner);

        pet1 = new Pet();
        pet1.setName("Rex");
        pet1.setColor(PetsColor.BLACK);
        pet1.setBreed("Labrador");
        pet1.setBirthday(new Date(122, 0, 1));
        pet1.setOwner(owner);

        pet2 = new Pet();
        pet2.setName("Whiskers");
        pet2.setColor(PetsColor.WHITE);
        pet2.setBreed("Siamese");
        pet2.setBirthday(new Date(123, Calendar.JANUARY, 1));
        pet2.setOwner(owner);

        petRepository.saveAll(Arrays.asList(pet1, pet2));
    }

    @Test
    void findByNameContaining_shouldFindPets() {
        Page<Pet> result = petRepository.findByNameContaining("ex", pageable);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Rex");
    }

    @Test
    void findByNameContaining_withEmptyName_shouldReturnAll() {
        Page<Pet> result = petRepository.findByNameContaining("", pageable);
        assertThat(result.getContent()).hasSize(2);
    }

    @Test
    void findByBirthdayBetween_shouldFindPetsInRange() {
        Date start = new Date(121, 11, 31);
        Date end = new Date(123, 0, 2); 
        Page<Pet> result = petRepository.findByBirthdayBetween(start, end, pageable);
        assertThat(result.getContent()).hasSize(2);
    }

    @Test
    void findByBirthdayBetween_withInvalidRange_shouldReturnEmpty() {
        Date start = new Date(123, 0, 2); 
        Date end = new Date(121, 11, 31); 
        Page<Pet> result = petRepository.findByBirthdayBetween(start, end, pageable);
        assertThat(result.getContent()).isEmpty();
    }

    @Test
    void findByOwnerId_withNegativeId_shouldReturnEmpty() {
        Page<PetDto> result = petRepository.findByOwnerId(-1L, pageable);
        assertThat(result.getContent()).isEmpty();
    }
    
    @Test
    void addFriend_shouldAddFriend() {
        Page<Pet> initialFriends = petRepository.findByFriends(List.of(pet2.getId()), pageable);
        assertThat(initialFriends.getContent()).isEmpty();
        petRepository.addFriend(pet1.getId(), pet2.getId());
        Page<Pet> friends = petRepository.findByFriends(List.of(pet2.getId()), pageable);
        assertThat(friends.getContent()).hasSize(1);
    }

    @Test
    void addFriend_withSameIds_shouldNotAdd() {
        Page<Pet> initialFriends = petRepository.findByFriends(List.of(pet1.getId()), pageable);
        int initialCount = initialFriends.getContent().size();
        petRepository.addFriend(pet1.getId(), pet1.getId());
        Page<Pet> friendsAfter = petRepository.findByFriends(List.of(pet1.getId()), pageable);
        assertThat(friendsAfter.getContent()).hasSize(initialCount);
    }

    @Test
    void removeFriend_shouldRemoveFriend() {
        petRepository.addFriend(pet1.getId(), pet2.getId());
        Page<Pet> friendsBefore = petRepository.findByFriends(List.of(pet2.getId()), pageable);
        assertThat(friendsBefore.getContent()).hasSize(1);
        petRepository.removeFriend(pet1.getId(), pet2.getId());
        Page<Pet> friendsAfter = petRepository.findByFriends(List.of(pet2.getId()), pageable);
        assertThat(friendsAfter.getContent()).isEmpty();
    }

    @Test
    void findByFriends_shouldFindPets() {
        petRepository.addFriend(pet1.getId(), pet2.getId());
        Page<Pet> result = petRepository.findByFriends(List.of(pet2.getId()), pageable);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Rex");
    }

    @Test
    void findAllSortedByName_shouldReturnSorted() {
        Page<Pet> result = petRepository.findAllSortedByName(pageable);
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Rex");
        assertThat(result.getContent().get(1).getName()).isEqualTo("Whiskers");
    }

    @Test
    void findAllSortedByBirthday_shouldReturnSorted() {
        Page<Pet> result = petRepository.findAllSortedByBirthday(pageable);
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Whiskers");
        assertThat(result.getContent().get(1).getName()).isEqualTo("Rex");
    }

    @Test
    void findWithFilters_withInvalidRange_shouldReturnEmpty() {
        Page<Pet> result = petRepository.findWithFilters(
                "Rex",
                List.of(PetsColor.BLACK),
                List.of("Labrador"),
                new Date(123, 0, 2), 
                new Date(121, 11, 31), 
                pageable
        );
        assertThat(result.getContent()).isEmpty();
    }
}