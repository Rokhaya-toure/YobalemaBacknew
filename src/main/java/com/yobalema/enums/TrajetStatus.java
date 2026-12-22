package com.yobalema.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

public enum TrajetStatus {
    DISPONIBLE("disponible"), COMPLET("complet"), TERMINE("termine"), ANNULE("annule");

    private final String value;

    TrajetStatus(String value) { this.value = value; }

    public String getValue() { return value; }

    public static TrajetStatus fromValue(String v) {
        for (TrajetStatus e : values()) if (e.value.equals(v)) return e;
        throw new IllegalArgumentException("Valeur inconnue : " + v);
    }

    /** Stocke la valeur en minuscules (comme Symfony) : 'en_attente', 'valide'... */
    @Converter
    public static class Conv implements AttributeConverter<TrajetStatus, String> {
        @Override public String convertToDatabaseColumn(TrajetStatus e) { return e == null ? null : e.value; }
        @Override public TrajetStatus convertToEntityAttribute(String s) { return s == null ? null : fromValue(s); }
    }
}