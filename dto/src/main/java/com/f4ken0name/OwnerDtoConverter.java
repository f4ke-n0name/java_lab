package com.f4ken0name;


import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class OwnerDtoConverter {

    public static OwnerDto fromPutToDto(OwnerDtoPut put) {
        List<PetDto> pets = null;
        if (put.pets() != null) {
            pets = put.pets().stream()
                    .map(id -> new PetDto(
                            id,
                            null,
                            null,
                            null,
                            null,
                            put.id(),
                            Set.of()
                    ))
                    .collect(Collectors.toList());
        }

        return new OwnerDto(
                put.id(),
                put.name(),
                put.birthday(),
                pets
        );
    }
}
