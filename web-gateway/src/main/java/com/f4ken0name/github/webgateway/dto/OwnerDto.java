package com.f4ken0name.github.webgateway.dto;

import java.util.Date;
import java.util.List;

public record OwnerDto(Long id, String name, Date birthday, List<PetDto> pets) {
}