package com.f4ken0name.github.models;


import com.f4ken0name.github.utils.PetsColor;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "pet")
public class Pet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private Date birthday;
    @Column
    private String breed;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PetsColor color;

    @ManyToOne
    @JoinColumn(name = "owner_id")
    private Owner owner;

    @ManyToMany
    @JoinTable(
            name = "pet_friends",
            joinColumns = @JoinColumn(name = "pet_id"),
            inverseJoinColumns = @JoinColumn(name = "friend_id")
    )
    private Set<Pet> friends = new HashSet<>();

    public Pet(Long id, String name, Date birthday, PetsColor color, Owner owner) {
        this.id = id;
        this.name = name;
        this.birthday = birthday;
        this.color = color;
        this.owner = owner;
    }

    public Pet() {
    }
}
