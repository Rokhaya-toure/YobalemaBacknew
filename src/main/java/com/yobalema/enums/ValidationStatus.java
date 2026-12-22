package com.yobalema.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

public enum ValidationStatus {
    EN_ATTENTE("en_attente"), VALIDE("valide"), REJETE("rejete");

    private final String value;

    ValidationStatus(String value) { this.value = value; }

    public String getValue() { return value; }

    public static ValidationStatus fromValue(String v) {
        for (ValidationStatus e : values()) if (e.value.equals(v)) return e;
        throw new IllegalArgumentException("Valeur inconnue : " + v);
    }

    public String getLabel() {
        return switch (this) {
            case EN_ATTENTE -> "En attente";
            case VALIDE -> "Validé";
            case REJETE -> "Rejeté";
        };
    }

    /** Stocke la valeur en minuscules (comme Symfony) : 'en_attente', 'valide'... */
    @Converter
    public static class Conv implements AttributeConverter<ValidationStatus, String> {
        @Override public String convertToDatabaseColumn(ValidationStatus e) { return e == null ? null : e.value; }
        @Override public ValidationStatus convertToEntityAttribute(String s) { return s == null ? null : fromValue(s); }
    }
}