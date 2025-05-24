package com.f4ken0name.github.ownerservice.models;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "owner")
public class Owner {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column
    private Date birthday;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Transient
    private List<Long> petIds;
}