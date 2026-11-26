package com.gestion.app.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
@Converter
public class PermissionCodeSetConverter implements AttributeConverter<Set<PermissionCode>, String> {
    @Override
    public String convertToDatabaseColumn(Set<PermissionCode> attribute) {
        return attribute == null ? null :
                attribute.stream()
                        .map(Enum::name)
                        .collect(Collectors.joining(","));
    }
    @Override
    public Set<PermissionCode> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) return new HashSet<>();
        return Arrays.stream(dbData.split(","))
                .map(PermissionCode::valueOf)
                .collect(Collectors.toSet());
    }
}

