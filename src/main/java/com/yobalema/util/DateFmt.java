package com.yobalema.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** Mêmes formats de date que les réponses Symfony. */
public final class DateFmt {
    private DateFmt() {}

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static String dt(LocalDateTime d) { return d == null ? null : d.format(DT); }
    public static String dt(LocalDate d) { return d == null ? null : d.atStartOfDay().format(DT); }
    public static String time(LocalTime t) { return t == null ? null : t.format(TIME); }
    /** Équivalent du format('c') de PHP. */
    public static String iso(LocalDateTime d) {
        return d == null ? null : d.atZone(ZoneId.systemDefault()).toOffsetDateTime().toString();
    }
}
