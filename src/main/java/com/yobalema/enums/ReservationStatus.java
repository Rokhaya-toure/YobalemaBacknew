package com.yobalema.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

public enum ReservationStatus {
    EN_ATTENTE("en_attente"), ACCEPTEE("acceptee"), REFUSEE("refusee"), ANNULEE("annulee"), TERMINEE("terminee");

    private final String value;

    ReservationStatus(String value) { this.value = value; }

    public String getValue() { return value; }

    public static ReservationStatus fromValue(String v) {
        for (ReservationStatus e : values()) if (e.value.equals(v)) return e;
        throw new IllegalArgumentException("Valeur inconnue : " + v);
    }

    /** Stocke la valeur en minuscules (comme Symfony) : 'en_attente', 'valide'... */
    @Converter
    public static class Conv implements AttributeConverter<ReservationStatus, String> {
        @Override public String convertToDatabaseColumn(ReservationStatus e) { return e == null ? null : e.value; }
        @Override public ReservationStatus convertToEntityAttribute(String s) { return s == null ? null : fromValue(s); }
    }
}
