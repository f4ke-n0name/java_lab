package com.f4ken0name.github.dto;

import com.f4ken0name.github.utils.PetsColor;

import java.util.Date;
import java.util.Set;

public record PetDto(Long id, String name, Date birthday, String breed, PetsColor color, Long owner_id,
                     Set<Long> friendsIds) {
}