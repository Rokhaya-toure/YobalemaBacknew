package com.yobalema.util;

import com.yobalema.entity.User;
import java.util.Objects;

/** Fonctionne que l'id de User soit Integer ou Long. */
public final class Ids {
    private Ids() {}

    public static Long of(User u) {
        if (u == null) return null;
        Number n = u.getId();
        return n == null ? null : n.longValue();
    }

    public static boolean same(User a, User b) {
        return a != null && b != null && Objects.equals(of(a), of(b));
    }
}
