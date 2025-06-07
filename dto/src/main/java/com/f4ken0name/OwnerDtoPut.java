package com.f4ken0name;

import java.util.Date;
import java.util.List;

public record OwnerDtoPut(Long id, String name, Date birthday, List<Long> pets) {
}