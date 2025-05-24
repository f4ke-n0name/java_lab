package com.f4ken0name.github.petservice.models;

import com.f4ken0name.github.petservice.utils.PetsColor;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "pets")
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private Date birthday;

    @Column(length = 50)
    private String breed;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PetsColor color;

    @Column(name = "owner_id", nullable = false)
    private Long ownerId;

    @ElementCollection
    @CollectionTable(
            name = "pet_friends",
            joinColumns = @JoinColumn(name = "pet_id")
    )
    @Column(name = "friend_id")
    private Set<Long> friendIds = new HashSet<>();

    public void addFriend(Long friendId) {
        if (!friendIds.contains(friendId)) {
            friendIds.add(friendId);
        }
    }

    public void removeFriend(Long friendId) {
        friendIds.remove(friendId);
    }
    public void updateFriends(List<Long> newFriendIds) {
        this.friendIds = new HashSet<>(newFriendIds);
    }
}